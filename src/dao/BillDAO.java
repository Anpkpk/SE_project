package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import model.Bill;
import model.Booking;
import model.User;
import java.math.BigDecimal;
import java.sql.SQLIntegrityConstraintViolationException;

public class BillDAO extends DAO {

    public BillDAO() {
        super();
    }

    /**
     * Insert a new payment bill into tblBill.
     *
     * @param bill bill to persist
     * @return true if inserted successfully, false otherwise
     */
    public boolean addBill(Bill bill) {
        if (bill == null
                || bill.getBooking() == null || bill.getBooking().getId() <= 0
                || bill.getCreator() == null || bill.getCreator().getId() <= 0
                || bill.getAmount() == null || bill.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        String sql = "INSERT INTO tblBill(idbooking, iduser, paymentdate, amount, paymenttype, note) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        LocalDateTime paymentDate = bill.getPaymentDate() != null ? bill.getPaymentDate() : LocalDateTime.now();
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getBooking().getId());
            ps.setInt(2, bill.getCreator().getId());
            ps.setTimestamp(3, Timestamp.valueOf(paymentDate));
            ps.setBigDecimal(4, bill.getAmount());
            ps.setString(5, bill.getPaymentType() != null ? bill.getPaymentType().trim() : "");
            ps.setString(6, bill.getNote() != null ? bill.getNote().trim() : "");
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    bill.setId(generatedKeys.getInt(1));
                }
            }
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add bill for booking id=" + bill.getBooking().getId(), e);
        }
    }

    /**
     * Get all bills associated with a specific booking.
     *
     * @param idBooking booking ID
     * @return list of bills
     */
    public ArrayList<Bill> getBillByBooking(int idBooking) {
        ArrayList<Bill> result = new ArrayList<Bill>();
        String sql = "SELECT bl.id, bl.paymentdate, bl.amount, bl.paymenttype, bl.note, "
                + "bl.idbooking, u.id AS iduser, u.name AS username_full, u.position "
                + "FROM tblBill bl "
                + "JOIN tblUser u ON u.id = bl.iduser "
                + "WHERE bl.idbooking = ? "
                + "ORDER BY bl.paymentdate ASC, bl.id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bill bill = new Bill();
                    bill.setId(rs.getInt("id"));
                    Timestamp paymentTs = rs.getTimestamp("paymentdate");
                    bill.setPaymentDate(paymentTs != null ? paymentTs.toLocalDateTime() : null);
                    bill.setAmount(rs.getBigDecimal("amount"));
                    bill.setPaymentType(rs.getString("paymenttype"));
                    bill.setNote(rs.getString("note"));

                    Booking booking = new Booking();
                    booking.setId(rs.getInt("idbooking"));
                    bill.setBooking(booking);

                    User creator = new User();
                    creator.setId(rs.getInt("iduser"));
                    creator.setName(rs.getString("username_full"));
                    creator.setPosition(rs.getString("position"));
                    bill.setCreator(creator);

                    result.add(bill);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load bills of booking id=" + idBooking, e);
        }
        return result;
    }

    /**
     * Get all bills for bookings that used a specific room within [startDate, endDate].
     *
     * @param idRoom    room ID
     * @param startDate period start date
     * @param endDate   period end date
     * @return list of bills
     */
    public ArrayList<Bill> getBillByRoom(int idRoom, LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<Bill> result = new ArrayList<Bill>();
        if (idRoom <= 0 || startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String sql = "SELECT DISTINCT bl.id, bl.paymentdate, bl.amount, bl.paymenttype, bl.note, "
                + "bl.idbooking, u.id AS iduser, u.name AS username_full "
                + "FROM tblBill bl "
                + "JOIN tblBookedRoom br ON br.idbooking = bl.idbooking "
                + "JOIN tblUser u ON u.id = bl.iduser "
                + "WHERE br.idroom = ? AND br.ischeckin = 1 "
                + "AND br.checkout > ? AND br.checkin < ? "
                + "ORDER BY bl.paymentdate ASC, bl.id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRoom);
            ps.setTimestamp(2, Timestamp.valueOf(startDate));
            ps.setTimestamp(3, Timestamp.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bill bill = new Bill();
                    bill.setId(rs.getInt("id"));
                    Timestamp paymentTs = rs.getTimestamp("paymentdate");
                    bill.setPaymentDate(paymentTs != null ? paymentTs.toLocalDateTime() : null);
                    bill.setAmount(rs.getBigDecimal("amount"));
                    bill.setPaymentType(rs.getString("paymenttype"));
                    bill.setNote(rs.getString("note"));

                    Booking booking = new Booking();
                    booking.setId(rs.getInt("idbooking"));
                    bill.setBooking(booking);

                    User creator = new User();
                    creator.setId(rs.getInt("iduser"));
                    creator.setName(rs.getString("username_full"));
                    bill.setCreator(creator);

                    result.add(bill);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load bills of room id=" + idRoom, e);
        }
        return result;
    }
}
