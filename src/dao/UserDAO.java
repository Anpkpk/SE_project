package dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import model.User;
import util.PasswordUtil;

public class UserDAO extends DAO {
    private static final Logger LOG = LoggerFactory.getLogger(UserDAO.class);

    public UserDAO() {
        super();
    }

    /**
     * Check login credentials using PBKDF2 verification and populate id, name, position.
     * Automatically upgrades legacy plaintext passwords in tblUser upon successful login.
     *
     * @param user user containing username and raw password
     * @return true if valid credentials exist, false otherwise
     * @throws DataAccessException if the database cannot be queried
     */
    public boolean checkLogin(User user) {
        if (user == null
                || user.getUsername() == null || user.getUsername().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            return false;
        }

        String rawPassword = user.getPassword();
        String sql = "SELECT id, name, password, position FROM tblUser WHERE username = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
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
                            upgradeLegacyPassword(con, userId, rawPassword);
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
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check login for user '" + user.getUsername() + "'", e);
        }
        return false;
    }

    /**
     * Insert a new user with a PBKDF2-hashed password.
     *
     * @return true if inserted, false if input is invalid or the username already exists
     * @throws DataAccessException on other database errors
     */
    public boolean addUser(User user) {
        if (user == null
                || isBlank(user.getName())
                || isBlank(user.getUsername())
                || isBlank(user.getPassword())
                || isBlank(user.getPosition())) {
            return false;
        }

        String sql = "INSERT INTO tblUser(name, username, password, position) VALUES(?, ?, ?, ?)";
        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
        } catch (SQLIntegrityConstraintViolationException e) {
            LOG.warn("Cannot add user '{}': {}", user.getUsername(), e.getMessage());
            return false;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add user '" + user.getUsername() + "'", e);
        }
    }

    /**
     * Update a user's password with a newly generated PBKDF2 hash.
     *
     * @throws DataAccessException on database errors
     */
    public boolean updatePassword(int userId, String newRawPassword) {
        if (userId <= 0 || isBlank(newRawPassword)) {
            return false;
        }
        String sql = "UPDATE tblUser SET password = ? WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashPassword(newRawPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update password of user id=" + userId, e);
        }
    }

    private void upgradeLegacyPassword(Connection con, int userId, String rawPassword) {
        String sql = "UPDATE tblUser SET password = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashPassword(rawPassword));
            ps.setInt(2, userId);
            ps.executeUpdate();
            LOG.info("Upgraded legacy plaintext password of user id={}", userId);
        } catch (SQLException e) {
            // Login still succeeds; the upgrade is retried on the next login
            LOG.warn("Failed to upgrade legacy password of user id={}", userId, e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
