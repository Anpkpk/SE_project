package test.unit;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.junit.Assert;
import org.junit.Test;
import dao.DAO;
import dao.UserDAO;
import model.User;
import util.PasswordUtil;

public class UserDaoTest extends DaoTestSupport {
    private UserDAO ud = new UserDAO();

    @Test
    public void testCheckLoginManagerSuccess() {
        User user = new User();
        user.setUsername("manager");
        user.setPassword("manager");

        Assert.assertTrue(ud.checkLogin(user));
        Assert.assertEquals(1, user.getId());
        Assert.assertEquals("Manager", user.getName());
        Assert.assertEquals("manager", user.getPosition());
        Assert.assertNull(user.getPassword());
    }

    @Test
    public void testCheckLoginSellerSuccess() {
        User user = new User();
        user.setUsername("seller");
        user.setPassword("seller");

        Assert.assertTrue(ud.checkLogin(user));
        Assert.assertEquals(2, user.getId());
        Assert.assertEquals("Seller", user.getName());
        Assert.assertEquals("seller", user.getPosition());
        Assert.assertNull(user.getPassword());
    }

    @Test
    public void testCheckLoginWrongPassword() {
        User user = new User();
        user.setUsername("manager");
        user.setPassword("wrong_password");

        Assert.assertFalse(ud.checkLogin(user));
        Assert.assertEquals(0, user.getId());
    }

    @Test
    public void testCheckLoginUnknownUsername() {
        User user = new User();
        user.setUsername("nonexistent_user");
        user.setPassword("any");

        Assert.assertFalse(ud.checkLogin(user));
    }

    @Test
    public void testCheckLoginNullUser() {
        Assert.assertFalse(ud.checkLogin(null));
    }

    @Test
    public void testPasswordUtilSaltedPbkdf2() {
        String hash1 = PasswordUtil.hashPassword("secret123");
        String hash2 = PasswordUtil.hashPassword("secret123");

        Assert.assertTrue(PasswordUtil.isHashed(hash1));
        Assert.assertNotEquals(hash1, hash2);
        Assert.assertTrue(PasswordUtil.verifyPassword("secret123", hash1));
        Assert.assertTrue(PasswordUtil.verifyPassword("secret123", hash2));
        Assert.assertFalse(PasswordUtil.verifyPassword("wrong", hash1));
        Assert.assertFalse(PasswordUtil.verifyPassword("secret123", "plaintext"));
    }

    @Test
    public void testAddUserStoresHashedPassword() {
        runInRollbackTransaction(() -> {
            User newUser = new User("junit_seller", "Pass@2026", "JUnit Seller", "seller");
            Assert.assertTrue(ud.addUser(newUser));
            Assert.assertTrue(newUser.getId() > 0);
            Assert.assertNull(newUser.getPassword());

            try (PreparedStatement ps = DAO.con.prepareStatement(
                    "SELECT password FROM tblUser WHERE id = ?")) {
                ps.setInt(1, newUser.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    Assert.assertTrue(rs.next());
                    String stored = rs.getString("password");
                    Assert.assertTrue(PasswordUtil.isHashed(stored));
                    Assert.assertNotEquals("Pass@2026", stored);
                }
            }

            User loginAttempt = new User();
            loginAttempt.setUsername("junit_seller");
            loginAttempt.setPassword("Pass@2026");
            Assert.assertTrue(ud.checkLogin(loginAttempt));
            Assert.assertEquals("JUnit Seller", loginAttempt.getName());
        });
    }

    @Test
    public void testUpdatePassword() {
        runInRollbackTransaction(() -> {
            Assert.assertTrue(ud.updatePassword(2, "NewSeller#123"));

            User oldAttempt = new User();
            oldAttempt.setUsername("seller");
            oldAttempt.setPassword("seller");
            Assert.assertFalse(ud.checkLogin(oldAttempt));

            User newAttempt = new User();
            newAttempt.setUsername("seller");
            newAttempt.setPassword("NewSeller#123");
            Assert.assertTrue(ud.checkLogin(newAttempt));
        });
    }
}