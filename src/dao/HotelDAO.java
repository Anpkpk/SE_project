package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import model.Hotel;

public class HotelDAO extends DAO {

    public HotelDAO() {
        super();
    }

    public ArrayList<Hotel> getAllHotels() {
        ArrayList<Hotel> result = new ArrayList<Hotel>();
        String sql = "SELECT id, name, address, star, des FROM tblHotel ORDER BY id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapHotel(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load hotels", e);
        }
        return result;
    }

    public boolean addHotel(Hotel hotel) {
        if (hotel == null || hotel.getName() == null || hotel.getName().trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO tblHotel(name, address, star, des) VALUES(?, ?, ?, ?)";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, hotel.getName().trim());
            ps.setString(2, hotel.getAddress() != null ? hotel.getAddress().trim() : "");
            ps.setInt(3, hotel.getStarLevel());
            ps.setString(4, hotel.getDes() != null ? hotel.getDes().trim() : "");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    hotel.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add hotel '" + hotel.getName() + "'", e);
        }
    }

    public boolean updateHotel(Hotel hotel) {
        if (hotel == null || hotel.getId() <= 0
                || hotel.getName() == null || hotel.getName().trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE tblHotel SET name = ?, address = ?, star = ?, des = ? WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hotel.getName().trim());
            ps.setString(2, hotel.getAddress() != null ? hotel.getAddress().trim() : "");
            ps.setInt(3, hotel.getStarLevel());
            ps.setString(4, hotel.getDes() != null ? hotel.getDes().trim() : "");
            ps.setInt(5, hotel.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update hotel id=" + hotel.getId(), e);
        }
    }

    private Hotel mapHotel(ResultSet rs) throws SQLException {
        Hotel h = new Hotel();
        h.setId(rs.getInt("id"));
        h.setName(rs.getString("name"));
        h.setAddress(rs.getString("address"));
        h.setStarLevel(rs.getInt("star"));
        h.setDes(rs.getString("des"));
        return h;
    }
}
