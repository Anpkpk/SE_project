package test.unit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    private LocalDateTime date(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay();
    }

    private void assertMoneyEquals(String expected, BigDecimal actual) {
        Assert.assertNotNull(actual);
        Assert.assertEquals("Expected " + expected + " but was " + actual,
                0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    public void testBookedRoomTotalDayStandard() {
        BookedRoom br = new BookedRoom();
        br.setCheckin(date(2020, 5, 1));
        br.setCheckout(date(2020, 5, 6));
        Assert.assertEquals(5, br.getTotalDay());
    }

    @Test
    public void testBookedRoomTotalDayEdgeCases() {
        BookedRoom brNull = new BookedRoom();
        Assert.assertEquals(0, brNull.getTotalDay());

        BookedRoom brSameDay = new BookedRoom();
        brSameDay.setCheckin(date(2020, 5, 5));
        brSameDay.setCheckout(date(2020, 5, 5));
        Assert.assertEquals(0, brSameDay.getTotalDay());

        BookedRoom brReversed = new BookedRoom();
        brReversed.setCheckin(date(2020, 5, 10));
        brReversed.setCheckout(date(2020, 5, 5));
        Assert.assertEquals(0, brReversed.getTotalDay());
    }

    @Test
    public void testUsedServiceTotal() {
        Service breakfast = new Service("Breakfast", "portion", new BigDecimal("10"), "Buffet");
        UsedService us = new UsedService(breakfast, new BigDecimal("10"), 3, new BigDecimal("5"));
        assertMoneyEquals("25", us.getTotal());
    }

    @Test
    public void testBookedRoomTotalWithServicesAndSaleoff() {
        Room room = new Room("101", "single", new BigDecimal("200"), "garden view");
        BookedRoom br = new BookedRoom(
                date(2020, 5, 1),
                date(2020, 5, 4), // 3 days -> 600
                new BigDecimal("200"),
                new BigDecimal("50"), // room saleoff -> 550
                true,
                room);

        Service breakfast = new Service("Breakfast", "portion", new BigDecimal("10"), "Buffet");
        br.getListUsedService().add(new UsedService(breakfast, new BigDecimal("10"), 2, BigDecimal.ZERO)); // +20 -> 570

        assertMoneyEquals("570", br.getTotal());
    }

    @Test
    public void testBookingTotalMultipleRoomsAndSaleoff() {
        Booking booking = new Booking();
        booking.setSaleoff(new BigDecimal("30"));

        Room r1 = new Room("101", "single", new BigDecimal("200"), "");
        BookedRoom br1 = new BookedRoom(
                date(2020, 5, 1),
                date(2020, 5, 3), // 2 * 200 = 400
                new BigDecimal("200"), BigDecimal.ZERO, true, r1);

        Room r2 = new Room("105", "double", new BigDecimal("150"), "");
        BookedRoom br2 = new BookedRoom(
                date(2020, 5, 1),
                date(2020, 5, 4), // 3 * 150 - 20 = 430
                new BigDecimal("150"), new BigDecimal("20"), true, r2);

        booking.getBookedRoom().add(br1);
        booking.getBookedRoom().add(br2);

        // 400 + 430 - 30 = 800
        assertMoneyEquals("800", booking.getTotal());
    }

    @Test
    public void testBookingTotalEmpty() {
        Booking booking = new Booking();
        assertMoneyEquals("0", booking.getTotal());
    }

    @Test
    public void testBigDecimalPrecision() {
        Room room = new Room("101", "single", new BigDecimal("1000000.15"), "");
        BookedRoom br = new BookedRoom(
                date(2020, 5, 1),
                date(2020, 5, 4),
                new BigDecimal("1000000.15"),
                new BigDecimal("0.05"),
                true,
                room);
        Booking booking = new Booking();
        booking.getBookedRoom().add(br);
        booking.setSaleoff(new BigDecimal("0.10"));
        // 3 * 1000000.15 - 0.05 - 0.10 = 3000000.30
        assertMoneyEquals("3000000.30", booking.getTotal());
    }
}
