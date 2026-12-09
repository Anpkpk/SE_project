package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.User;

public class UserDAO extends DAO {

    public UserDAO() {
        super();
    }

    /**
     * Check login credentials and populate id, name, position on the given User object.
     *
     * @param user user containing username and password
     * @return true if valid credentials exist, false otherwise
     */
    public boolean checkLogin(User user) {
        boolean result = false;
        if (con == null || user == null) {
            return false;
        }
        String sql = "SELECT id, name, position FROM tblUser WHERE username = ? AND password = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt("id"));
                    user.setName(rs.getString("name"));
                    user.setPosition(rs.getString("position"));
                    result = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
