package test.unit;

import java.math.BigDecimal;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;
import dao.RoomDAO;
import model.Room;

public class RoomDaoTest extends DaoTestSupport {
    private RoomDAO rd = new RoomDAO();

    @Test
    public void testSearchRoomException1() {
        String key = "xxxxxxxxxx";
        ArrayList<Room> listRoom = rd.searchRoom(key);
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(0, listRoom.size());
    }

    @Test
    public void testSearchRoomException2() {
        String key = "rn";
        ArrayList<Room> listRoom = rd.searchRoom(key);
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(0, listRoom.size());
    }

    @Test
    public void testSearchRoomStandard1() {
        String key = "1";
        ArrayList<Room> listRoom = rd.searchRoom(key);
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(6, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertTrue(room.getName().toLowerCase().contains(key.toLowerCase()));
        }
    }

    @Test
    public void testSearchRoomStandard2() {
        String key = "3";
        ArrayList<Room> listRoom = rd.searchRoom(key);
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(2, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertTrue(room.getName().toLowerCase().contains(key.toLowerCase()));
        }
    }

    @Test
    public void testUpdateRoom() {
        String newType = "test type";
        String newDes = "test des";
        BigDecimal newPrice = new BigDecimal("5");
        String key = "102";

        runInRollbackTransaction(() -> {
            ArrayList<Room> lr = rd.searchRoom(key);
            Assert.assertFalse(lr.isEmpty());
            lr.get(0).setType(newType);
            lr.get(0).setDes(newDes);
            lr.get(0).setPrice(newPrice);
            Assert.assertTrue(rd.updateRoom(lr.get(0)));

            // Verify updated row inside uncommitted transaction
            ArrayList<Room> updated = rd.searchRoom(key);
            Assert.assertTrue(updated.get(0).getName().contains(key));
            Assert.assertEquals(newType, updated.get(0).getType());
            assertMoneyEquals(newPrice, updated.get(0).getPrice());
            Assert.assertEquals(newDes, updated.get(0).getDes());
        });
    }

    @Test
    public void testUpdateRoomNotFound() {
        Room nonExisting = new Room("999", "vip", new BigDecimal("999"), "not in database");
        nonExisting.setId(9999);
        Assert.assertFalse(rd.updateRoom(nonExisting));
    }

    @Test
    public void testSearchFreeRoom1() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 4, 28),
                date(2020, 4, 30));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(10, listRoom.size());
    }

    @Test
    public void testSearchFreeRoom2() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 4, 28),
                date(2020, 5, 1));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(7, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertNotEquals(1, room.getId());
            Assert.assertNotEquals(3, room.getId());
            Assert.assertNotEquals(5, room.getId());
        }
    }

    @Test
    public void testSearchFreeRoom3() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 5, 1),
                date(2020, 5, 6));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(7, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertNotEquals(1, room.getId());
            Assert.assertNotEquals(3, room.getId());
            Assert.assertNotEquals(5, room.getId());
        }
    }

    @Test
    public void testSearchFreeRoom4() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 5, 2),
                date(2020, 5, 5));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(8, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertNotEquals(3, room.getId());
            Assert.assertNotEquals(5, room.getId());
        }
    }

    @Test
    public void testSearchFreeRoom5() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 5, 9),
                date(2020, 5, 11));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(9, listRoom.size());
        for (Room room : listRoom) {
            Assert.assertNotEquals(1, room.getId());
        }
    }

    @Test
    public void testSearchFreeRoom6() {
        ArrayList<Room> listRoom = rd.searchFreeRoom(
                date(2020, 5, 11),
                date(2020, 5, 13));
        Assert.assertNotNull(listRoom);
        Assert.assertEquals(10, listRoom.size());
    }
}
