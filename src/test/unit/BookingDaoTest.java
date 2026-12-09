package test.unit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import org.junit.Assert;
import org.junit.Test;
import dao.BookingDAO;
import dao.RoomDAO;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Room;
import model.User;

public class BookingDaoTest extends DaoTestSupport {
    private BookingDAO bd = new BookingDAO();

    private Booking createBooking(int creatorId, int clientId) {
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(date(2020, Calendar.APRIL, 20));

        User creator = new User();
        creator.setId(creatorId);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(clientId);
        booking.setClient(client);
        return booking;
    }

    private BookedRoom createBookedRoom(int roomId, Date checkin, Date checkout, float price) {
        Room room = new Room();
        room.setId(roomId);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(price);
        br.setSaleoff(0);
        br.setCheckin(checkin);
        br.setCheckout(checkout);
        return br;
    }

    @Test
    public void testAddBooking1() {
        // Exception: room 1 is already booked during 30/04 - 02/05/2020
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 28), date(2020, Calendar.MAY, 1), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBooking2() {
        // Exception: same room booked twice in overlapping periods within one booking
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 26), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBooking3() {
        // Standard: 1 free room booked successfully
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    date(2020, Calendar.APRIL, 24),
                    date(2020, Calendar.APRIL, 27));
            Assert.assertNotNull(fr);
            for (Room r : fr) {
                Assert.assertNotEquals(1, r.getId());
            }
        });
    }

    @Test
    public void testAddBooking4() {
        // Standard: 2 free rooms booked in a single transaction
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));
        booking.getBookedRoom().add(createBookedRoom(
                5, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    date(2020, Calendar.APRIL, 24),
                    date(2020, Calendar.APRIL, 27));
            Assert.assertNotNull(fr);
            for (Room r : fr) {
                Assert.assertNotEquals(1, r.getId());
                Assert.assertNotEquals(5, r.getId());
            }
        });
    }

    @Test
    public void testAddBookingInvalidClient() {
        // Exception: client does not exist in DB
        Booking booking = createBooking(2, 9999);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingInvalidRoom() {
        // Exception: room does not exist in DB
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                9999, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testGetBillofRoom1() {
        // Standard: 1 booked, startDate < checkin < checkout < endDate
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.MAY, 4), date(2020, Calendar.MAY, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(950f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom2() {
        // Standard: 1 booked, checkin < startDate < checkout < endDate
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.MAY, 7), date(2020, Calendar.MAY, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(570f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom3() {
        // Standard: 1 booked, startDate < checkin < endDate < checkout
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.MAY, 4), date(2020, Calendar.MAY, 7));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(380f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom4() {
        // Standard: 2 bookings within [startDate, endDate]
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.APRIL, 28), date(2020, Calendar.MAY, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(2, lbk.size());
        Assert.assertEquals(400f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Pierre", lbk.get(0).getClient().getName());
        Assert.assertEquals(950f, lbk.get(1).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(1).getClient().getName());
    }

    @Test
    public void testGetBillofRoom5() {
        // Exception: 0 bookings (checkin < checkout <= startDate < endDate)
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.MAY, 10), date(2020, Calendar.MAY, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }

    @Test
    public void testGetBillofRoom6() {
        // Exception: 0 bookings (startDate < endDate <= checkin < checkout)
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, Calendar.APRIL, 1), date(2020, Calendar.APRIL, 29));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }

    @Test
    public void testAddBookingSameDayCheckout() {
        // Exception: checkin == checkout
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 25), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingReversedDates() {
        // Exception: checkin > checkout
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 28), date(2020, Calendar.APRIL, 25), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativePrice() {
        // Exception: room price < 0
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), -100));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativeRoomSaleoff() {
        // Exception: booked room saleoff < 0
        Booking booking = createBooking(2, 6);
        BookedRoom br = createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200);
        br.setSaleoff(-50);
        booking.getBookedRoom().add(br);

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativeBookingSaleoff() {
        // Exception: booking-level saleoff < 0
        Booking booking = createBooking(2, 6);
        booking.setSaleoff(-10);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, Calendar.APRIL, 25), date(2020, Calendar.APRIL, 28), 200));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }
}
