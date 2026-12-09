package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
     */
    public ArrayList<Room> searchRoom(String key) {
        ArrayList<Room> result = new ArrayList<Room>();
        if (con == null || key == null) {
            return result;
        }
        String sql = "SELECT * FROM tblRoom WHERE name LIKE ? ORDER BY id ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + key + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room rm = new Room();
                    rm.setId(rs.getInt("id"));
                    rm.setName(rs.getString("name"));
                    rm.setType(rs.getString("type"));
                    rm.setPrice(rs.getFloat("price"));
                    rm.setDes(rs.getString("des"));
                    result.add(rm);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Update an existing room's details in tblRoom.
     *
     * @param rm room with updated fields
     * @return true if a matching row was updated, false otherwise
     */
    public boolean updateRoom(Room rm) {
        if (con == null || rm == null || rm.getId() <= 0
                || rm.getName() == null || rm.getName().trim().isEmpty()
                || rm.getType() == null || rm.getType().trim().isEmpty()
                || rm.getPrice() < 0) {
            return false;
        }
        String sql = "UPDATE tblRoom SET name = ?, type = ?, price = ?, des = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rm.getName());
            ps.setString(2, rm.getType());
            ps.setFloat(3, rm.getPrice());
            ps.setString(4, rm.getDes());
            ps.setInt(5, rm.getId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Search all rooms that are available (not booked) between checkin and checkout.
     *
     * @param checkin  check-in date
     * @param checkout check-out date
     * @return list of free rooms
     */
    public ArrayList<Room> searchFreeRoom(Date checkin, Date checkout) {
        ArrayList<Room> result = new ArrayList<Room>();
        if (con == null || checkin == null || checkout == null || !checkin.before(checkout)) {
            return result;
        }
        String sql = "SELECT * FROM tblRoom WHERE id NOT IN "
                + "(SELECT idroom FROM tblBookedRoom WHERE checkout > ? AND checkin < ?) "
                + "ORDER BY id ASC";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sdf.format(checkin));
            ps.setString(2, sdf.format(checkout));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room rm = new Room();
                    rm.setId(rs.getInt("id"));
                    rm.setName(rs.getString("name"));
                    rm.setType(rs.getString("type"));
                    rm.setPrice(rs.getFloat("price"));
                    rm.setDes(rs.getString("des"));
                    result.add(rm);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
