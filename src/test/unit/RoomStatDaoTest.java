package test.unit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.Assert;
import org.junit.Test;
import dao.RoomStatDAO;
import model.RoomStat;

public class RoomStatDaoTest {

    @Test
    public void testGetRoomStat1() {
        // Standard: 2 rooms with revenue in [05/05/2020, 11/05/2020]
        RoomStatDAO rsd = new RoomStatDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.MAY, 5).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 11).getTime();
        ArrayList<RoomStat> lrs = rsd.getRoomStat(startDate, endDate);
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(5, lrs.get(0).getTotalDay());
        Assert.assertEquals(950f, lrs.get(0).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(1).getName().equalsIgnoreCase("105"));
        Assert.assertEquals(2, lrs.get(1).getTotalDay());
        Assert.assertEquals(300f, lrs.get(1).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(2).getName().equalsIgnoreCase("102"));
        Assert.assertEquals(0, lrs.get(2).getTotalDay());
        Assert.assertEquals(0f, lrs.get(2).getTotalIncome(), 0.00001f);
    }

    @Test
    public void testGetRoomStat2() {
        // Standard: 4 rooms with revenue in [01/04/2020, 31/12/2020]
        RoomStatDAO rsd = new RoomStatDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.APRIL, 1).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.DECEMBER, 31).getTime();
        ArrayList<RoomStat> lrs = rsd.getRoomStat(startDate, endDate);
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(7, lrs.get(0).getTotalDay());
        Assert.assertEquals(1350f, lrs.get(0).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(1).getName().equalsIgnoreCase("103"));
        Assert.assertEquals(6, lrs.get(1).getTotalDay());
        Assert.assertEquals(1200f, lrs.get(1).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(2).getName().equalsIgnoreCase("105"));
        Assert.assertEquals(7, lrs.get(2).getTotalDay());
        Assert.assertEquals(1050f, lrs.get(2).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(3).getName().equalsIgnoreCase("202"));
        Assert.assertEquals(4, lrs.get(3).getTotalDay());
        Assert.assertEquals(600f, lrs.get(3).getTotalIncome(), 0.00001f);
        Assert.assertTrue(lrs.get(4).getName().equalsIgnoreCase("102"));
        Assert.assertEquals(0, lrs.get(4).getTotalDay());
        Assert.assertEquals(0f, lrs.get(4).getTotalIncome(), 0.00001f);
    }

    @Test
    public void testGetRoomStat3() {
        // Exception: no bookings in [01/07/2020, 31/12/2020]
        RoomStatDAO rsd = new RoomStatDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.JULY, 1).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.DECEMBER, 31).getTime();
        ArrayList<RoomStat> lrs = rsd.getRoomStat(startDate, endDate);
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(0, lrs.get(0).getTotalDay());
        Assert.assertEquals(0f, lrs.get(0).getTotalIncome(), 0.00001f);
    }
}
