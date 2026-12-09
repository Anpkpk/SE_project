package dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import model.User;
import util.PasswordUtil;

public class UserDAO extends DAO {

    public UserDAO() {
        super();
    }

    /**
     * Check login credentials using PBKDF2 verification and populate id, name, position.
     * Automatically upgrades legacy plaintext passwords in tblUser upon successful login.
     *
     * @param user user containing username and raw password
     * @return true if valid credentials exist, false otherwise
     */
    public boolean checkLogin(User user) {
        if (con == null || user == null
                || user.getUsername() == null || user.getUsername().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            return false;
        }

        String rawPassword = user.getPassword();
        String sql = "SELECT id, name, password, position FROM tblUser WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String storedPassword = rs.getString("password");
                    boolean matched;

                    if (PasswordUtil.isHashed(storedPassword)) {
                        matched = PasswordUtil.verifyPassword(rawPassword, storedPassword);
                    } else {
                        matched = storedPassword != null && MessageDigest.isEqual(
                                rawPassword.getBytes(StandardCharsets.UTF_8),
                                storedPassword.getBytes(StandardCharsets.UTF_8));
                        if (matched) {
                            upgradeLegacyPassword(userId, rawPassword);
                        }
                    }

                    if (matched) {
                        user.setId(userId);
                        user.setName(rs.getString("name"));
                        user.setPosition(rs.getString("position"));
                        user.setPassword(null);
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Insert a new user with a PBKDF2-hashed password.
     */
    public boolean addUser(User user) {
        if (con == null || user == null
                || isBlank(user.getName())
                || isBlank(user.getUsername())
                || isBlank(user.getPassword())
                || isBlank(user.getPosition())) {
            return false;
        }

        String sql = "INSERT INTO tblUser(name, username, password, position) VALUES(?, ?, ?, ?)";
        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName().trim());
            ps.setString(2, user.getUsername().trim());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPosition().trim());
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
            }
            user.setPassword(null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update a user's password with a newly generated PBKDF2 hash.
     */
    public boolean updatePassword(int userId, String newRawPassword) {
        if (con == null || userId <= 0 || isBlank(newRawPassword)) {
            return false;
        }
        String sql = "UPDATE tblUser SET password = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashPassword(newRawPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void upgradeLegacyPassword(int userId, String rawPassword) {
        String sql = "UPDATE tblUser SET password = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashPassword(rawPassword));
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}