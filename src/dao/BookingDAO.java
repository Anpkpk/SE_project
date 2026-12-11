package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Room;
import model.Service;
import model.UsedService;
import model.User;

public class BookingDAO extends DAO {
    private static final Logger LOG = LoggerFactory.getLogger(BookingDAO.class);

    public BookingDAO() {
        super();
    }

    /**
     * Insert a new booking into the database, including its booked rooms,
     * within a single transaction using deterministic row-level locking (SELECT ... FOR UPDATE).
     * If called inside an outer transaction, only the work of this call is rolled back (via a savepoint).
     *
     * @param b booking to persist
     * @return true if added successfully, false if validation fails, any room is unavailable,
     *         or the client/creator/room does not exist
     * @throws DataAccessException on other database errors
     */
    public boolean addBooking(Booking b) {
        if (!isValidBooking(b)) {
            return false;
        }

        try (Connection con = getConnection()) {
            boolean externalTransaction = !con.getAutoCommit();
            Savepoint savepoint = null;
            if (externalTransaction) {
                savepoint = con.setSavepoint();
            } else {
                con.setAutoCommit(false);
            }

            try {
                boolean inserted = insertBooking(con, b);
                if (inserted) {
                    if (!externalTransaction) {
                        con.commit();
                    }
                } else {
                    rollbackTransaction(con, externalTransaction, savepoint);
                    resetGeneratedIds(b);
                }
                return inserted;
            } catch (SQLIntegrityConstraintViolationException e) {
                rollbackTransaction(con, externalTransaction, savepoint);
                resetGeneratedIds(b);
                LOG.warn("Booking rejected by database constraint: {}", e.getMessage());
                return false;
            } catch (SQLException e) {
                try {
                    rollbackTransaction(con, externalTransaction, savepoint);
                    resetGeneratedIds(b);
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                if (!externalTransaction) {
                    con.setAutoCommit(true);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add booking for client id=" + b.getClient().getId(), e);
        }
    }

    /**
     * @return false if a room does not exist or is already booked in the requested period
     */
    private boolean insertBooking(Connection con, Booking b) throws SQLException {
        String sqlLockRoom = "SELECT id FROM tblRoom WHERE id = ? FOR UPDATE";
        String sqlCheckBookedRoom = "SELECT id FROM tblBookedRoom "
                + "WHERE idroom = ? AND checkout > ? AND checkin < ? FOR UPDATE";
        String sqlAddBooking = "INSERT INTO tblBooking(idcreator, idclient, bookingdate, saleoff, note) "
                + "VALUES(?, ?, ?, ?, ?)";
        String sqlAddBookedRoom = "INSERT INTO tblBookedRoom(idbooking, idroom, checkin, checkout, price, saleoff, ischeckin, note) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";

        // Lock and validate all rooms in ascending room-ID order before inserting tblBooking
        // to prevent deadlocks on multi-room bookings and avoid orphaned IDs on rejection.
        List<BookedRoom> sortedRooms = new ArrayList<BookedRoom>(b.getBookedRoom());
        sortedRooms.sort(Comparator.comparingInt(br -> br.getRoom().getId()));

        for (BookedRoom br : sortedRooms) {
            try (PreparedStatement psLockRoom = con.prepareStatement(sqlLockRoom)) {
                psLockRoom.setInt(1, br.getRoom().getId());
                try (ResultSet rsRoom = psLockRoom.executeQuery()) {
                    if (!rsRoom.next()) {
                        LOG.info("Booking rejected: room id={} does not exist", br.getRoom().getId());
                        return false;
                    }
                }
            }

            try (PreparedStatement psCheck = con.prepareStatement(sqlCheckBookedRoom)) {
                psCheck.setInt(1, br.getRoom().getId());
                psCheck.setTimestamp(2, Timestamp.valueOf(br.getCheckin()));
                psCheck.setTimestamp(3, Timestamp.valueOf(br.getCheckout()));
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        LOG.info("Booking rejected: room id={} is already booked between {} and {}",
                                br.getRoom().getId(), br.getCheckin(), br.getCheckout());
                        return false;
                    }
                }
            }
        }

        LocalDateTime bookedDate = b.getBookedDate() != null ? b.getBookedDate() : LocalDateTime.now();
        try (PreparedStatement ps = con.prepareStatement(sqlAddBooking, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getCreator().getId());
            ps.setInt(2, b.getClient().getId());
            ps.setTimestamp(3, Timestamp.valueOf(bookedDate));
            ps.setBigDecimal(4, b.getSaleoff() != null ? b.getSaleoff() : BigDecimal.ZERO);
            ps.setString(5, b.getNote() != null ? b.getNote() : "");
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Failed to retrieve generated booking ID");
                }
                b.setId(generatedKeys.getInt(1));
            }
        }

        for (BookedRoom br : b.getBookedRoom()) {
            try (PreparedStatement psRoom = con.prepareStatement(sqlAddBookedRoom, Statement.RETURN_GENERATED_KEYS)) {
                psRoom.setInt(1, b.getId());
                psRoom.setInt(2, br.getRoom().getId());
                psRoom.setTimestamp(3, Timestamp.valueOf(br.getCheckin()));
                psRoom.setTimestamp(4, Timestamp.valueOf(br.getCheckout()));
                psRoom.setBigDecimal(5, br.getPrice());
                psRoom.setBigDecimal(6, br.getSaleoff() != null ? br.getSaleoff() : BigDecimal.ZERO);
                psRoom.setBoolean(7, br.isChecked());
                psRoom.setString(8, br.getNote() != null ? br.getNote() : "");
                psRoom.executeUpdate();

                try (ResultSet generatedKeys = psRoom.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        br.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
        return true;
    }

    private boolean isValidBooking(Booking b) {
        if (b == null
                || b.getCreator() == null || b.getCreator().getId() <= 0
                || b.getClient() == null || b.getClient().getId() <= 0
                || b.getBookedRoom() == null || b.getBookedRoom().isEmpty()
                || (b.getSaleoff() != null && b.getSaleoff().compareTo(BigDecimal.ZERO) < 0)) {
            return false;
        }
        List<BookedRoom> rooms = b.getBookedRoom();
        for (int i = 0; i < rooms.size(); i++) {
            BookedRoom br = rooms.get(i);
            if (br == null || br.getRoom() == null || br.getRoom().getId() <= 0
                    || br.getCheckin() == null || br.getCheckout() == null
                    || !br.getCheckin().isBefore(br.getCheckout())
                    || !br.getCheckin().toLocalDate().isBefore(br.getCheckout().toLocalDate())
                    || br.getPrice() == null || br.getPrice().compareTo(BigDecimal.ZERO) < 0
                    || (br.getSaleoff() != null && br.getSaleoff().compareTo(BigDecimal.ZERO) < 0)) {
                return false;
            }
            BigDecimal roomGross = br.getPrice().multiply(BigDecimal.valueOf(br.getTotalDay()));
            if (br.getSaleoff() != null && br.getSaleoff().compareTo(roomGross) > 0) {
                return false;
            }
            for (int j = i + 1; j < rooms.size(); j++) {
                BookedRoom other = rooms.get(j);
                if (other != null && other.getRoom() != null
                        && br.getRoom().getId() == other.getRoom().getId()
                        && other.getCheckin() != null && other.getCheckout() != null
                        && br.getCheckout().isAfter(other.getCheckin())
                        && br.getCheckin().isBefore(other.getCheckout())) {
                    return false;
                }
            }
        }
        if (b.getSaleoff() != null && b.getSaleoff().compareTo(b.getSubtotal()) > 0) {
            return false;
        }
        return true;
    }

    private void resetGeneratedIds(Booking b) {
        if (b == null) {
            return;
        }
        b.setId(0);
        if (b.getBookedRoom() != null) {
            for (BookedRoom br : b.getBookedRoom()) {
                if (br != null) {
                    br.setId(0);
                }
            }
        }
    }

    private void rollbackTransaction(Connection con, boolean externalTransaction, Savepoint savepoint)
            throws SQLException {
        if (externalTransaction) {
            if (savepoint != null) {
                con.rollback(savepoint);
            }
        } else {
            con.rollback();
        }
    }

    /**
     * Get list of checked-in bookings involving the specified room between startDate and endDate.
     * Booking-level sale-off is prorated across checked-in rooms of the booking, and one-time
     * charges/discounts (saleoff, used services) are attributed to the period containing check-in
     * so they match {@link RoomStatDAO#getRoomStat}.
     *
     * @param idroom    room ID
     * @param startDate start of statistic period
     * @param endDate   end of statistic period
     * @return list of bookings clipped to [startDate, endDate]
     */
    public ArrayList<Booking> getBookingOfRoom(int idroom, LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<Booking> result = new ArrayList<Booking>();
        if (idroom <= 0 || startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String sql = "SELECT a.id AS idbookedroom, a.checkin AS raw_checkin, "
                + "GREATEST(a.checkin, ?) AS checkin, "
                + "LEAST(a.checkout, ?) AS checkout, a.price, a.saleoff AS roomsaleoff, a.note AS roomnote, "
                + "b.id AS idbooking, b.saleoff AS bookingsaleoff, "
                + "(SELECT COUNT(*) FROM tblBookedRoom br2 WHERE br2.idbooking = b.id AND br2.ischeckin = 1) AS checked_room_cnt, "
                + "c.id AS idclient, c.name, c.address, c.idcard, c.tel "
                + "FROM tblBookedRoom a, tblBooking b, tblClient c "
                + "WHERE a.idroom = ? AND a.ischeckin = 1 AND a.checkout > ? AND a.checkin < ? "
                + "AND b.id = a.idbooking AND c.id = b.idclient "
                + "ORDER BY a.checkin ASC, a.id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            ps.setInt(3, idroom);
            ps.setTimestamp(4, Timestamp.valueOf(startDate));
            ps.setTimestamp(5, Timestamp.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp rawCheckinTs = rs.getTimestamp("raw_checkin");
                    boolean includeOneTimeCharges = rawCheckinTs != null
                            && !rawCheckinTs.toLocalDateTime().isBefore(startDate);

                    Booking b = new Booking();
                    b.setId(rs.getInt("idbooking"));
                    BigDecimal bookingSaleoff = rs.getBigDecimal("bookingsaleoff");
                    int checkedRoomCount = Math.max(1, rs.getInt("checked_room_cnt"));
                    if (includeOneTimeCharges && bookingSaleoff != null) {
                        b.setSaleoff(checkedRoomCount == 1
                                ? bookingSaleoff
                                : bookingSaleoff.divide(BigDecimal.valueOf(checkedRoomCount), 6, RoundingMode.HALF_UP));
                    } else {
                        b.setSaleoff(BigDecimal.ZERO);
                    }

                    Client c = new Client();
                    c.setId(rs.getInt("idclient"));
                    c.setName(rs.getString("name"));
                    c.setAddress(rs.getString("address"));
                    c.setIdCard(rs.getString("idcard"));
                    c.setTel(rs.getString("tel"));
                    b.setClient(c);

                    BookedRoom br = new BookedRoom();
                    br.setId(rs.getInt("idbookedroom"));
                    br.setSaleoff(includeOneTimeCharges ? rs.getBigDecimal("roomsaleoff") : BigDecimal.ZERO);
                    br.setPrice(rs.getBigDecimal("price"));
                    br.setNote(rs.getString("roomnote"));
                    Timestamp checkinTs = rs.getTimestamp("checkin");
                    Timestamp checkoutTs = rs.getTimestamp("checkout");
                    br.setCheckin(checkinTs != null ? checkinTs.toLocalDateTime() : null);
                    br.setCheckout(checkoutTs != null ? checkoutTs.toLocalDateTime() : null);
                    br.setChecked(true);
                    br.setListUsedService(includeOneTimeCharges
                            ? getUsedServicesByBookedRoom(con, br.getId())
                            : new ArrayList<UsedService>());
                    b.getBookedRoom().add(br);

                    result.add(b);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load bookings of room id=" + idroom, e);
        }
        return result;
    }

    private ArrayList<UsedService> getUsedServicesByBookedRoom(Connection con, int bookedRoomId) throws SQLException {
        ArrayList<UsedService> services = new ArrayList<UsedService>();
        String sql = "SELECT us.id, us.quantity, us.price, us.saleoff, "
                + "s.id AS idservice, s.name, s.unity, s.price AS serviceprice, s.des "
                + "FROM tblUsedService us "
                + "LEFT JOIN tblService s ON s.id = us.idservice "
                + "WHERE us.idbookedroom = ? "
                + "ORDER BY us.id ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookedRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Service s = new Service();
                    s.setId(rs.getInt("idservice"));
                    s.setName(rs.getString("name"));
                    s.setUnity(rs.getString("unity"));
                    BigDecimal servicePrice = rs.getBigDecimal("serviceprice");
                    s.setPrice(servicePrice != null ? servicePrice : BigDecimal.ZERO);
                    s.setDes(rs.getString("des"));

                    UsedService us = new UsedService();
                    us.setId(rs.getInt("id"));
                    us.setService(s);
                    us.setQuantity(rs.getInt("quantity"));
                    us.setPrice(rs.getBigDecimal("price"));
                    us.setSaleoff(rs.getBigDecimal("saleoff"));
                    services.add(us);
                }
            }
        }
        return services;
    }

    /**
     * Search bookings by client name, ID card, or booking ID (blank returns all bookings, newest first).
     */
    public ArrayList<Booking> searchBookings(String keyword) {
        ArrayList<Booking> result = new ArrayList<Booking>();
        String key = keyword != null ? keyword.trim() : "";
        String escapedKey = escapeLike(key);
        String sql = "SELECT bk.id, bk.bookingdate, bk.saleoff, bk.note, "
                + "c.id AS idclient, c.name AS cname, c.idcard, c.address, c.tel, c.email, "
                + "u.id AS iduser, u.name AS uname, u.position "
                + "FROM tblBooking bk "
                + "JOIN tblClient c ON c.id = bk.idclient "
                + "JOIN tblUser u ON u.id = bk.idcreator "
                + "WHERE (? = '' OR c.name LIKE ? ESCAPE '!' OR c.idcard LIKE ? ESCAPE '!' OR CAST(bk.id AS CHAR) = ?) "
                + "ORDER BY bk.id DESC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, "%" + escapedKey + "%");
            ps.setString(3, "%" + escapedKey + "%");
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("id"));
                    Timestamp bd = rs.getTimestamp("bookingdate");
                    b.setBookedDate(bd != null ? bd.toLocalDateTime() : null);
                    b.setSaleoff(rs.getBigDecimal("saleoff"));
                    b.setNote(rs.getString("note"));

                    Client c = new Client();
                    c.setId(rs.getInt("idclient"));
                    c.setName(rs.getString("cname"));
                    c.setIdCard(rs.getString("idcard"));
                    c.setAddress(rs.getString("address"));
                    c.setTel(rs.getString("tel"));
                    c.setEmail(rs.getString("email"));
                    b.setClient(c);

                    User u = new User();
                    u.setId(rs.getInt("iduser"));
                    u.setName(rs.getString("uname"));
                    u.setPosition(rs.getString("position"));
                    b.setCreator(u);

                    b.setBookedRoom(getBookedRoomsByBooking(con, b.getId()));
                    result.add(b);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search bookings by keyword '" + key + "'", e);
        }
        return result;
    }

    private ArrayList<BookedRoom> getBookedRoomsByBooking(Connection con, int bookingId) throws SQLException {
        ArrayList<BookedRoom> list = new ArrayList<BookedRoom>();
        String sql = "SELECT br.id, br.checkin, br.checkout, br.price, br.saleoff, br.ischeckin, br.note, "
                + "r.id AS idroom, r.name AS rname, r.type AS rtype, r.price AS rprice, r.des AS rdes "
                + "FROM tblBookedRoom br "
                + "JOIN tblRoom r ON r.id = br.idroom "
                + "WHERE br.idbooking = ? ORDER BY br.id ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setId(rs.getInt("idroom"));
                    r.setName(rs.getString("rname"));
                    r.setType(rs.getString("rtype"));
                    r.setPrice(rs.getBigDecimal("rprice"));
                    r.setDes(rs.getString("rdes"));

                    BookedRoom br = new BookedRoom();
                    br.setId(rs.getInt("id"));
                    br.setRoom(r);
                    Timestamp ci = rs.getTimestamp("checkin");
                    Timestamp co = rs.getTimestamp("checkout");
                    br.setCheckin(ci != null ? ci.toLocalDateTime() : null);
                    br.setCheckout(co != null ? co.toLocalDateTime() : null);
                    br.setPrice(rs.getBigDecimal("price"));
                    br.setSaleoff(rs.getBigDecimal("saleoff"));
                    br.setChecked(rs.getBoolean("ischeckin"));
                    br.setNote(rs.getString("note"));
                    br.setListUsedService(getUsedServicesByBookedRoom(con, br.getId()));
                    list.add(br);
                }
            }
        }
        return list;
    }

    public boolean checkInBookedRoom(int bookedRoomId) {
        if (bookedRoomId <= 0) {
            return false;
        }
        String sql = "UPDATE tblBookedRoom SET ischeckin = 1 WHERE id = ? AND ischeckin = 0";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookedRoomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check in bookedRoom id=" + bookedRoomId, e);
        }
    }

    public boolean checkInBooking(int bookingId) {
        if (bookingId <= 0) {
            return false;
        }
        String sql = "UPDATE tblBookedRoom SET ischeckin = 1 WHERE idbooking = ? AND ischeckin = 0";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check in booking id=" + bookingId, e);
        }
    }

    /**
     * Cancel an unchecked-in, unbilled booking inside a single transaction
     * using row-level locking (SELECT ... FOR UPDATE) to prevent race conditions
     * with concurrent check-in or billing.
     *
     * @return true if cancelled, false if booking is already checked in, has bills, or does not exist
     */
    public boolean cancelBooking(int bookingId) {
        if (bookingId <= 0) {
            return false;
        }
        try (Connection con = getConnection()) {
            boolean externalTransaction = !con.getAutoCommit();
            Savepoint savepoint = null;
            if (externalTransaction) {
                savepoint = con.setSavepoint();
            } else {
                con.setAutoCommit(false);
            }
            try {
                try (PreparedStatement psLockBooking = con.prepareStatement(
                        "SELECT id FROM tblBooking WHERE id = ? FOR UPDATE")) {
                    psLockBooking.setInt(1, bookingId);
                    try (ResultSet rs = psLockBooking.executeQuery()) {
                        if (!rs.next()) {
                            rollbackTransaction(con, externalTransaction, savepoint);
                            return false;
                        }
                    }
                }
                try (PreparedStatement psCheck = con.prepareStatement(
                        "SELECT id, ischeckin FROM tblBookedRoom WHERE idbooking = ? FOR UPDATE")) {
                    psCheck.setInt(1, bookingId);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        while (rs.next()) {
                            if (rs.getBoolean("ischeckin")) {
                                rollbackTransaction(con, externalTransaction, savepoint);
                                return false;
                            }
                        }
                    }
                }
                try (PreparedStatement psBill = con.prepareStatement(
                        "SELECT id FROM tblBill WHERE idbooking = ? FOR UPDATE")) {
                    psBill.setInt(1, bookingId);
                    try (ResultSet rs = psBill.executeQuery()) {
                        if (rs.next()) {
                            rollbackTransaction(con, externalTransaction, savepoint);
                            return false;
                        }
                    }
                }
                try (PreparedStatement psDelUsedSvc = con.prepareStatement(
                        "DELETE us FROM tblUsedService us "
                        + "JOIN tblBookedRoom br ON br.id = us.idbookedroom "
                        + "WHERE br.idbooking = ?")) {
                    psDelUsedSvc.setInt(1, bookingId);
                    psDelUsedSvc.executeUpdate();
                }
                try (PreparedStatement psDelRooms = con.prepareStatement(
                        "DELETE FROM tblBookedRoom WHERE idbooking = ?")) {
                    psDelRooms.setInt(1, bookingId);
                    psDelRooms.executeUpdate();
                }
                int deleted;
                try (PreparedStatement psDelBooking = con.prepareStatement(
                        "DELETE FROM tblBooking WHERE id = ?")) {
                    psDelBooking.setInt(1, bookingId);
                    deleted = psDelBooking.executeUpdate();
                }
                if (deleted > 0) {
                    if (!externalTransaction) {
                        con.commit();
                    }
                    return true;
                }
                rollbackTransaction(con, externalTransaction, savepoint);
                return false;
            } catch (SQLException e) {
                try {
                    rollbackTransaction(con, externalTransaction, savepoint);
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                if (!externalTransaction) {
                    con.setAutoCommit(true);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to cancel booking id=" + bookingId, e);
        }
    }

    private static String escapeLike(String keyword) {
        return keyword.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}