package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import model.BookedRoom;
import model.Booking;
import model.Client;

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
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        boolean result = true;
        boolean externalTransaction = false;

        try {
            externalTransaction = !con.getAutoCommit();
            if (!externalTransaction) {
                con.setAutoCommit(false);
            }

            Date bookedDate = b.getBookedDate() != null ? b.getBookedDate() : new Date();
            try (PreparedStatement ps = con.prepareStatement(sqlAddBooking, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, b.getCreator().getId());
                ps.setInt(2, b.getClient().getId());
                ps.setString(3, sdf.format(bookedDate));
                ps.setFloat(4, b.getSaleoff());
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
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement psCheck = con.prepareStatement(sqlCheckBookedRoom)) {
                    psCheck.setInt(1, br.getRoom().getId());
                    psCheck.setString(2, sdf.format(br.getCheckin()));
                    psCheck.setString(3, sdf.format(br.getCheckout()));
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            result = false;
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement psRoom = con.prepareStatement(sqlAddBookedRoom, Statement.RETURN_GENERATED_KEYS)) {
                    psRoom.setInt(1, b.getId());
                    psRoom.setInt(2, br.getRoom().getId());
                    psRoom.setString(3, sdf.format(br.getCheckin()));
                    psRoom.setString(4, sdf.format(br.getCheckout()));
                    psRoom.setFloat(5, br.getPrice());
                    psRoom.setFloat(6, br.getSaleoff());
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
                con.rollback();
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
                || b.getSaleoff() < 0) {
            return false;
        }
        for (BookedRoom br : b.getBookedRoom()) {
            if (br == null || br.getRoom() == null || br.getRoom().getId() <= 0
                    || br.getCheckin() == null || br.getCheckout() == null
                    || !br.getCheckin().before(br.getCheckout())
                    || br.getPrice() < 0 || br.getSaleoff() < 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get list of checked-in bookings involving the specified room between startDate and endDate.
     *
     * @param idroom    room ID
     * @param startDate start of statistic period
     * @param endDate   end of statistic period
     * @return list of bookings clipped to [startDate, endDate]
     */
    public ArrayList<Booking> getBookingOfRoom(int idroom, Date startDate, Date endDate) {
        ArrayList<Booking> result = new ArrayList<Booking>();
        if (con == null || idroom <= 0 || startDate == null || endDate == null || !startDate.before(endDate)) {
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
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sdf.format(startDate));
            ps.setString(2, sdf.format(endDate));
            ps.setInt(3, idroom);
            ps.setString(4, sdf.format(startDate));
            ps.setString(5, sdf.format(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getInt("idbooking"));
                    b.setSaleoff(rs.getFloat("bookingsaleoff"));

                    Client c = new Client();
                    c.setId(rs.getInt("idclient"));
                    c.setName(rs.getString("name"));
                    c.setAddress(rs.getString("address"));
                    c.setIdCard(rs.getString("idcard"));
                    c.setTel(rs.getString("tel"));
                    b.setClient(c);

                    BookedRoom br = new BookedRoom();
                    br.setId(rs.getInt("idbookedroom"));
                    br.setSaleoff(rs.getFloat("roomsaleoff"));
                    br.setPrice(rs.getFloat("price"));
                    br.setCheckin(rs.getDate("checkin"));
                    br.setCheckout(rs.getDate("checkout"));
                    br.setChecked(true);
                    b.getBookedRoom().add(br);

                    result.add(b);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}