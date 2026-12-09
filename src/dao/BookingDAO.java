package dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Service;
import model.UsedService;

public class BookingDAO extends DAO {

    public BookingDAO() {
        super();
    }

    /**
     * Insert a new booking into the database, including its booked rooms,
     * within a single transaction using row-level locking (SELECT ... FOR UPDATE).
     *
     * @param b booking to persist
     * @return true if added successfully, false if validation fails, any room is unavailable, or error occurs
     */
    public boolean addBooking(Booking b) {
        if (!isValidBooking(b)) {
            return false;
        }

        String sqlAddBooking = "INSERT INTO tblBooking(idcreator, idclient, bookingdate, saleoff, note) "
                + "VALUES(?, ?, ?, ?, ?)";
        String sqlLockRoom = "SELECT id FROM tblRoom WHERE id = ? FOR UPDATE";
        String sqlCheckBookedRoom = "SELECT id FROM tblBookedRoom "
                + "WHERE idroom = ? AND checkout > ? AND checkin < ? FOR UPDATE";
        String sqlAddBookedRoom = "INSERT INTO tblBookedRoom(idbooking, idroom, checkin, checkout, price, saleoff, ischeckin) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        boolean result = true;
        boolean externalTransaction = false;
        Savepoint savepoint = null;

        try {
            externalTransaction = !con.getAutoCommit();
            if (!externalTransaction) {
                con.setAutoCommit(false);
            } else {
                savepoint = con.setSavepoint();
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
                    if (generatedKeys.next()) {
                        b.setId(generatedKeys.getInt(1));
                    } else {
                        throw new Exception("Failed to retrieve generated booking ID");
                    }
                }
            }

            // Lock each room row, validate availability, and insert each booked room
            for (BookedRoom br : b.getBookedRoom()) {
                try (PreparedStatement psLockRoom = con.prepareStatement(sqlLockRoom)) {
                    psLockRoom.setInt(1, br.getRoom().getId());
                    try (ResultSet rsRoom = psLockRoom.executeQuery()) {
                        if (!rsRoom.next()) {
                            result = false;
                            rollbackTransaction(externalTransaction, savepoint);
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
                            result = false;
                            rollbackTransaction(externalTransaction, savepoint);
                            return false;
                        }
                    }
                }

                try (PreparedStatement psRoom = con.prepareStatement(sqlAddBookedRoom, Statement.RETURN_GENERATED_KEYS)) {
                    psRoom.setInt(1, b.getId());
                    psRoom.setInt(2, br.getRoom().getId());
                    psRoom.setTimestamp(3, Timestamp.valueOf(br.getCheckin()));
                    psRoom.setTimestamp(4, Timestamp.valueOf(br.getCheckout()));
                    psRoom.setBigDecimal(5, br.getPrice());
                    psRoom.setBigDecimal(6, br.getSaleoff() != null ? br.getSaleoff() : BigDecimal.ZERO);
                    psRoom.setBoolean(7, br.isChecked());
                    psRoom.executeUpdate();

                    try (ResultSet generatedKeys = psRoom.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            br.setId(generatedKeys.getInt(1));
                        }
                    }
                }
            }

            if (!externalTransaction) {
                con.commit();
            }
        } catch (Exception e) {
            result = false;
            try {
                rollbackTransaction(externalTransaction, savepoint);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            if (!externalTransaction) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception ex) {
                    result = false;
                    ex.printStackTrace();
                }
            }
        }
        return result;
    }

    private boolean isValidBooking(Booking b) {
        if (con == null || b == null
                || b.getCreator() == null || b.getCreator().getId() <= 0
                || b.getClient() == null || b.getClient().getId() <= 0
                || b.getBookedRoom() == null || b.getBookedRoom().isEmpty()
                || (b.getSaleoff() != null && b.getSaleoff().compareTo(BigDecimal.ZERO) < 0)) {
            return false;
        }
        for (BookedRoom br : b.getBookedRoom()) {
            if (br == null || br.getRoom() == null || br.getRoom().getId() <= 0
                    || br.getCheckin() == null || br.getCheckout() == null
                    || !br.getCheckin().isBefore(br.getCheckout())
                    || br.getPrice() == null || br.getPrice().compareTo(BigDecimal.ZERO) < 0
                    || (br.getSaleoff() != null && br.getSaleoff().compareTo(BigDecimal.ZERO) < 0)) {
                return false;
            }
        }
        return true;
    }

    private void rollbackTransaction(boolean externalTransaction, Savepoint savepoint) throws SQLException {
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
     *
     * @param idroom    room ID
     * @param startDate start of statistic period
     * @param endDate   end of statistic period
     * @return list of bookings clipped to [startDate, endDate]
     */
    public ArrayList<Booking> getBookingOfRoom(int idroom, LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<Booking> result = new ArrayList<Booking>();
        if (con == null || idroom <= 0 || startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String sql = "SELECT a.id AS idbookedroom, GREATEST(a.checkin, ?) AS checkin, "
                + "LEAST(a.checkout, ?) AS checkout, a.price, a.saleoff AS roomsaleoff, "
                + "b.id AS idbooking, b.saleoff AS bookingsaleoff, "
                + "c.id AS idclient, c.name, c.address, c.idcard, c.tel "
                + "FROM tblBookedRoom a, tblBooking b, tblClient c "
                + "WHERE a.idroom = ? AND a.ischeckin = 1 AND a.checkout > ? AND a.checkin < ? "
                + "AND b.id = a.idbooking AND c.id = b.idclient "
                + "ORDER BY a.checkin ASC, a.id ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            ps.setInt(3, idroom);
            ps.setTimestamp(4, Timestamp.valueOf(startDate));
            ps.setTimestamp(5, Timestamp.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("idbooking"));
                    b.setSaleoff(rs.getBigDecimal("bookingsaleoff"));

                    Client c = new Client();
                    c.setId(rs.getInt("idclient"));
                    c.setName(rs.getString("name"));
                    c.setAddress(rs.getString("address"));
                    c.setIdCard(rs.getString("idcard"));
                    c.setTel(rs.getString("tel"));
                    b.setClient(c);

                    BookedRoom br = new BookedRoom();
                    br.setId(rs.getInt("idbookedroom"));
                    br.setSaleoff(rs.getBigDecimal("roomsaleoff"));
                    br.setPrice(rs.getBigDecimal("price"));
                    Timestamp checkinTs = rs.getTimestamp("checkin");
                    Timestamp checkoutTs = rs.getTimestamp("checkout");
                    br.setCheckin(checkinTs != null ? checkinTs.toLocalDateTime() : null);
                    br.setCheckout(checkoutTs != null ? checkoutTs.toLocalDateTime() : null);
                    br.setChecked(true);
                    br.setListUsedService(getUsedServicesByBookedRoom(br.getId()));
                    b.getBookedRoom().add(br);

                    result.add(b);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private ArrayList<UsedService> getUsedServicesByBookedRoom(int bookedRoomId) throws SQLException {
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
}