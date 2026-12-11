package test.unit;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;
import dao.BookingDAO;
import dao.RoomDAO;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Room;
import model.User;
import java.util.concurrent.*;

public class BookingDaoTest extends DaoTestSupport {
    private BookingDAO bd = new BookingDAO();

    private Booking createBooking(int creatorId, int clientId) {
        Booking booking = new Booking();
        booking.setSaleoff(BigDecimal.ZERO);
        booking.setBookedDate(date(2020, 4, 20));

        User creator = new User();
        creator.setId(creatorId);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(clientId);
        booking.setClient(client);
        return booking;
    }

    private BookedRoom createBookedRoom(int roomId, LocalDateTime checkin, LocalDateTime checkout, BigDecimal price) {
        Room room = new Room();
        room.setId(roomId);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(price);
        br.setSaleoff(BigDecimal.ZERO);
        br.setCheckin(checkin);
        br.setCheckout(checkout);
        return br;
    }

    @Test
    public void testAddBooking1() {
        // Exception: room 1 is already booked during 30/04 - 02/05/2020
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 28), date(2020, 5, 1), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBooking2() {
        // Exception: same room booked twice in overlapping periods within one booking
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 26), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBooking3() {
        // Standard: 1 free room booked successfully
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    date(2020, 4, 24),
                    date(2020, 4, 27));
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
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));
        booking.getBookedRoom().add(createBookedRoom(
                5, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    date(2020, 4, 24),
                    date(2020, 4, 27));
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
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingInvalidRoom() {
        // Exception: room does not exist in DB
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                9999, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingSavepointPreservesExternalTransaction() {
        runInRollbackTransaction(() -> {
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> rooms = rd.searchRoom("102");
            Assert.assertFalse(rooms.isEmpty());
            Room room102 = rooms.get(0);
            room102.setDes("updated before failing booking");
            Assert.assertTrue(rd.updateRoom(room102));

            // Failing booking (room 1 already booked during 30/04 - 02/05/2020)
            Booking failingBooking = createBooking(2, 6);
            failingBooking.getBookedRoom().add(createBookedRoom(
                    1, date(2020, 4, 28), date(2020, 5, 1), new BigDecimal("200")));
            Assert.assertFalse(bd.addBooking(failingBooking));

            // Prior update in the external transaction must still be intact
            ArrayList<Room> after = rd.searchRoom("102");
            Assert.assertEquals("updated before failing booking", after.get(0).getDes());
        });
    }

    @Test
    public void testGetBookingOfRoomPreservesDateTimeHoursMinutes() {
        runInRollbackTransaction(() -> {
            Booking booking = createBooking(2, 6);
            BookedRoom br = createBookedRoom(
                    2,
                    dateTime(2020, 8, 10, 14, 30),
                    dateTime(2020, 8, 12, 11, 15),
                    new BigDecimal("250"));
            br.setChecked(true);
            booking.getBookedRoom().add(br);
            Assert.assertTrue(bd.addBooking(booking));

            ArrayList<Booking> found = bd.getBookingOfRoom(
                    2, date(2020, 8, 1), date(2020, 8, 20));
            Assert.assertEquals(1, found.size());
            BookedRoom loaded = found.get(0).getBookedRoom().get(0);
            Assert.assertEquals(14, loaded.getCheckin().getHour());
            Assert.assertEquals(30, loaded.getCheckin().getMinute());
            Assert.assertEquals(11, loaded.getCheckout().getHour());
            Assert.assertEquals(15, loaded.getCheckout().getMinute());
        });
    }

    @Test
    public void testGetBillofRoom1() {
        // Standard: 1 booked, startDate < checkin < checkout < endDate
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 5, 4), date(2020, 5, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        assertMoneyEquals(new BigDecimal("950"), lbk.get(0).getTotal());
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom2() {
        // Standard: 1 booked, checkin < startDate < checkout < endDate
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 5, 7), date(2020, 5, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        assertMoneyEquals(new BigDecimal("570"), lbk.get(0).getTotal());
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom3() {
        // Standard: 1 booked, startDate < checkin < endDate < checkout
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 5, 4), date(2020, 5, 7));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        assertMoneyEquals(new BigDecimal("380"), lbk.get(0).getTotal());
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom4() {
        // Standard: 2 bookings within [startDate, endDate]
        // Pierre: 2d * 200 + 2*10 used service = 420; Tom: 5d * 190 = 950
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 4, 28), date(2020, 5, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(2, lbk.size());
        assertMoneyEquals(new BigDecimal("420"), lbk.get(0).getTotal());
        Assert.assertEquals("Pierre", lbk.get(0).getClient().getName());
        assertMoneyEquals(new BigDecimal("950"), lbk.get(1).getTotal());
        Assert.assertEquals("Tom", lbk.get(1).getClient().getName());
    }

    @Test
    public void testGetBillofRoom5() {
        // Exception: 0 bookings (checkin < checkout <= startDate < endDate)
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 5, 10), date(2020, 5, 11));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }

    @Test
    public void testGetBillofRoom6() {
        // Exception: 0 bookings (startDate < endDate <= checkin < checkout)
        ArrayList<Booking> lbk = bd.getBookingOfRoom(
                1, date(2020, 4, 1), date(2020, 4, 29));
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }

    @Test
    public void testAddBookingSameDayCheckout() {
        // Exception: checkin == checkout
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 25), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingReversedDates() {
        // Exception: checkin > checkout
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 28), date(2020, 4, 25), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativePrice() {
        // Exception: room price < 0
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("-100")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativeRoomSaleoff() {
        // Exception: booked room saleoff < 0
        Booking booking = createBooking(2, 6);
        BookedRoom br = createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200"));
        br.setSaleoff(new BigDecimal("-50"));
        booking.getBookedRoom().add(br);

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingNegativeBookingSaleoff() {
        // Exception: booking-level saleoff < 0
        Booking booking = createBooking(2, 6);
        booking.setSaleoff(new BigDecimal("-10"));
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
    }

    @Test
    public void testAddBookingSameDayDifferentHoursRejected() {
        // Exception: check-in and check-out on the same calendar day (0 nights)
        Booking booking = createBooking(2, 6);
        booking.getBookedRoom().add(createBookedRoom(
                1, dateTime(2020, 4, 25, 10, 0), dateTime(2020, 4, 25, 18, 0), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
        Assert.assertEquals(0, booking.getId());
    }

    @Test
    public void testAddBookingSaleoffExceedingSubtotalRejectedWithoutStaleId() {
        Booking booking = createBooking(2, 6);
        booking.setSaleoff(new BigDecimal("9999"));
        booking.getBookedRoom().add(createBookedRoom(
                1, date(2020, 4, 25), date(2020, 4, 28), new BigDecimal("200")));

        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBooking(booking)));
        Assert.assertEquals(0, booking.getId());
    }

    @Test
    public void testConcurrentReverseOrderMultiRoomBookingsDoNotDeadlock() throws Exception {
        // Two threads book (room 2, room 4) vs (room 4, room 2) in the same period.
        // Deterministic room-ID lock ordering must prevent deadlock and allow exactly one to succeed.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Booking b1 = createBooking(2, 6);
        b1.getBookedRoom().add(createBookedRoom(2, date(2021, 1, 10), date(2021, 1, 12), new BigDecimal("250")));
        b1.getBookedRoom().add(createBookedRoom(4, date(2021, 1, 10), date(2021, 1, 12), new BigDecimal("150")));

        Booking b2 = createBooking(2, 6);
        b2.getBookedRoom().add(createBookedRoom(4, date(2021, 1, 10), date(2021, 1, 12), new BigDecimal("150")));
        b2.getBookedRoom().add(createBookedRoom(2, date(2021, 1, 10), date(2021, 1, 12), new BigDecimal("250")));

        try {
            Future<Boolean> f1 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return bd.addBooking(b1);
            });
            Future<Boolean> f2 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return bd.addBooking(b2);
            });
            ready.await(5, TimeUnit.SECONDS);
            start.countDown();

            boolean r1 = f1.get(10, TimeUnit.SECONDS);
            boolean r2 = f2.get(10, TimeUnit.SECONDS);
            Assert.assertTrue("Exactly one booking should succeed without deadlock", r1 ^ r2);
        } finally {
            pool.shutdownNow();
            if (b1.getId() > 0) {
                bd.cancelBooking(b1.getId());
            }
            if (b2.getId() > 0) {
                bd.cancelBooking(b2.getId());
            }
        }
    }

    @Test
    public void testCancelBookingRejectsCheckedInAndAcceptsPending() {
        runInRollbackTransaction(() -> {
            Booking pending = createBooking(2, 6);
            pending.getBookedRoom().add(createBookedRoom(
                    2, date(2020, 10, 1), date(2020, 10, 3), new BigDecimal("250")));
            Assert.assertTrue(bd.addBooking(pending));
            Assert.assertTrue(bd.cancelBooking(pending.getId()));

            Booking checkedIn = createBooking(2, 6);
            BookedRoom br = createBookedRoom(
                    2, date(2020, 10, 5), date(2020, 10, 7), new BigDecimal("250"));
            br.setChecked(true);
            checkedIn.getBookedRoom().add(br);
            Assert.assertTrue(bd.addBooking(checkedIn));
            Assert.assertFalse(bd.cancelBooking(checkedIn.getId()));
        });
    }
}
