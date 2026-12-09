package test.unit;

import java.sql.Connection;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;
import dao.ClientDAO;
import dao.DAO;
import model.Client;

public class ClientDaoTest {
    private ClientDAO cd = new ClientDAO();

    @Test
    public void testSearchClientException() {
        String key = "xxxxxxxxxx";
        ArrayList<Client> listClient = cd.searchClient(key);
        Assert.assertNotNull(listClient);
        Assert.assertEquals(0, listClient.size());
    }

    @Test
    public void testSearchClientStandard() {
        String key = "Pierre";
        ArrayList<Client> listClient = cd.searchClient(key);
        Assert.assertNotNull(listClient);
        Assert.assertEquals(1, listClient.size());
        Assert.assertTrue(listClient.get(0).getName().toLowerCase()
                .contains(key.toLowerCase()));
    }

    @Test
    public void testAddClient() {
        Connection con = DAO.con;
        Client client = new Client("Test Client Unit", "999999", "Ha Noi",
                "0999999999", "testunit@gmail.com", "JUnit test client");
        try {
            con.setAutoCommit(false);
            Assert.assertTrue(cd.addClient(client));
            Assert.assertTrue(client.getId() > 0);

            ArrayList<Client> found = cd.searchClient("Test Client Unit");
            Assert.assertNotNull(found);
            Assert.assertEquals(1, found.size());
            Assert.assertEquals("999999", found.get(0).getIdCard());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail(e.getMessage());
        } finally {
            try {
                if (con != null && !con.getAutoCommit()) {
                    con.rollback();
                    con.setAutoCommit(true);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
