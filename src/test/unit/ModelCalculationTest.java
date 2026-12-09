package test.unit;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.Assert;
import org.junit.Test;
import model.BookedRoom;
import model.Booking;
import model.Room;
import model.Service;
import model.UsedService;

/**
 * Pure unit tests for model calculation logic (no MySQL connection required).
 */
public class ModelCalculationTest {

    private Date date(int year, int month, int day) {
        return new GregorianCalendar(year, month, day).getTime();
    }

    @Test
    public void testBookedRoomTotalDayStandard() {
        BookedRoom br = new BookedRoom();
        br.setCheckin(date(2020, Calendar.MAY, 1));
        br.setCheckout(date(2020, Calendar.MAY, 6));
        Assert.assertEquals(5, br.getTotalDay());
    }

    @Test
    public void testBookedRoomTotalDayEdgeCases() {
        BookedRoom brNull = new BookedRoom();
        Assert.assertEquals(0, brNull.getTotalDay());

        BookedRoom brSameDay = new BookedRoom();
        brSameDay.setCheckin(date(2020, Calendar.MAY, 5));
        brSameDay.setCheckout(date(2020, Calendar.MAY, 5));
        Assert.assertEquals(0, brSameDay.getTotalDay());

        BookedRoom brReversed = new BookedRoom();
        brReversed.setCheckin(date(2020, Calendar.MAY, 10));
        brReversed.setCheckout(date(2020, Calendar.MAY, 5));
        Assert.assertEquals(0, brReversed.getTotalDay());
    }

    @Test
    public void testUsedServiceTotal() {
        Service breakfast = new Service("Breakfast", "portion", 10f, "Buffet");
        UsedService us = new UsedService(breakfast, 10f, 3, 5f);
        Assert.assertEquals(25f, us.getTotal(), 0.00001f);
    }

    @Test
    public void testBookedRoomTotalWithServicesAndSaleoff() {
        Room room = new Room("101", "single", 200f, "garden view");
        BookedRoom br = new BookedRoom(
                date(2020, Calendar.MAY, 1),
                date(2020, Calendar.MAY, 4), // 3 days -> 600
                200f,
                50f, // room saleoff -> 550
                true,
                room);

        Service breakfast = new Service("Breakfast", "portion", 10f, "Buffet");
        br.getListUsedService().add(new UsedService(breakfast, 10f, 2, 0f)); // +20 -> 570

        Assert.assertEquals(570f, br.getTotal(), 0.00001f);
    }

    @Test
    public void testBookingTotalMultipleRoomsAndSaleoff() {
        Booking booking = new Booking();
        booking.setSaleoff(30f);

        Room r1 = new Room("101", "single", 200f, "");
        BookedRoom br1 = new BookedRoom(
                date(2020, Calendar.MAY, 1),
                date(2020, Calendar.MAY, 3), // 2 * 200 = 400
                200f, 0f, true, r1);

        Room r2 = new Room("105", "double", 150f, "");
        BookedRoom br2 = new BookedRoom(
                date(2020, Calendar.MAY, 1),
                date(2020, Calendar.MAY, 4), // 3 * 150 - 20 = 430
                150f, 20f, true, r2);

        booking.getBookedRoom().add(br1);
        booking.getBookedRoom().add(br2);

        // 400 + 430 - 30 = 800
        Assert.assertEquals(800f, booking.getTotal(), 0.00001f);
    }

    @Test
    public void testBookingTotalEmpty() {
        Booking booking = new Booking();
        Assert.assertEquals(0f, booking.getTotal(), 0.00001f);
    }
}
