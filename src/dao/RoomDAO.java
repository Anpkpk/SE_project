package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import model.Room;

public class RoomDAO extends DAO {

    public RoomDAO() {
        super();
    }

    /**
     * Search all rooms in tblRoom whose name contains the key.
     *
     * @param key search keyword
     * @return list of matching rooms
     * @throws DataAccessException on database errors
     */
    public ArrayList<Room> searchRoom(String key) {
        ArrayList<Room> result = new ArrayList<Room>();
        if (key == null) {
            return result;
        }
        String sql = "SELECT * FROM tblRoom WHERE name LIKE ? ORDER BY id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + key + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRoom(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search rooms by key '" + key + "'", e);
        }
        return result;
    }

    /**
     * Update an existing room's details in tblRoom.
     *
     * @param rm room with updated fields
     * @return true if a matching row was updated, false otherwise
     * @throws DataAccessException on database errors
     */
    public boolean updateRoom(Room rm) {
        if (rm == null || rm.getId() <= 0
                || rm.getName() == null || rm.getName().trim().isEmpty()
                || rm.getType() == null || rm.getType().trim().isEmpty()
                || rm.getPrice() == null || rm.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String sql = "UPDATE tblRoom SET name = ?, type = ?, price = ?, des = ? WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rm.getName());
            ps.setString(2, rm.getType());
            ps.setBigDecimal(3, rm.getPrice());
            ps.setString(4, rm.getDes());
            ps.setInt(5, rm.getId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update room id=" + rm.getId(), e);
        }
    }

    /**
     * Search all rooms that are available (not booked) between checkin and checkout.
     *
     * @param checkin  check-in date
     * @param checkout check-out date
     * @return list of free rooms
     * @throws DataAccessException on database errors
     */
    public ArrayList<Room> searchFreeRoom(LocalDateTime checkin, LocalDateTime checkout) {
        ArrayList<Room> result = new ArrayList<Room>();
        if (checkin == null || checkout == null || !checkin.isBefore(checkout)) {
            return result;
        }
        String sql = "SELECT * FROM tblRoom WHERE id NOT IN "
                + "(SELECT idroom FROM tblBookedRoom WHERE checkout > ? AND checkin < ?) "
                + "ORDER BY id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(checkin));
            ps.setTimestamp(2, Timestamp.valueOf(checkout));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRoom(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search free rooms from " + checkin + " to " + checkout, e);
        }
        return result;
    }

    private Room mapRoom(ResultSet rs) throws SQLException {
        Room rm = new Room();
        rm.setId(rs.getInt("id"));
        rm.setName(rs.getString("name"));
        rm.setType(rs.getString("type"));
        rm.setPrice(rs.getBigDecimal("price"));
        rm.setDes(rs.getString("des"));
        return rm;
    }
}
