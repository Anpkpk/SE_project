package test.unit;

import org.junit.Assert;
import org.junit.Test;
import dao.UserDAO;
import model.User;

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
}
