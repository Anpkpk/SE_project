package test.unit;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;
import dao.BookingDAO;
import dao.RoomStatDAO;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Room;
import model.RoomStat;
import model.User;

public class RoomStatDaoTest extends DaoTestSupport {
    private RoomStatDAO rsd = new RoomStatDAO();

    @Test
    public void testGetRoomStat1() {
        // Standard: 2 rooms with revenue in [05/05/2020, 11/05/2020]
        ArrayList<RoomStat> lrs = rsd.getRoomStat(
                date(2020, 5, 5),
                date(2020, 5, 11));
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(5, lrs.get(0).getTotalDay());
        assertMoneyEquals(new BigDecimal("950"), lrs.get(0).getTotalIncome());
        Assert.assertTrue(lrs.get(1).getName().equalsIgnoreCase("105"));
        Assert.assertEquals(2, lrs.get(1).getTotalDay());
        assertMoneyEquals(new BigDecimal("300"), lrs.get(1).getTotalIncome());
        Assert.assertTrue(lrs.get(2).getName().equalsIgnoreCase("102"));
        Assert.assertEquals(0, lrs.get(2).getTotalDay());
        assertMoneyEquals(BigDecimal.ZERO, lrs.get(2).getTotalIncome());
    }

    @Test
    public void testGetRoomStat2() {
        // Standard: 4 rooms with revenue in [01/04/2020, 31/12/2020]
        // Room 101: 400 + 20 (used service) + 950 = 1370
        ArrayList<RoomStat> lrs = rsd.getRoomStat(
                date(2020, 4, 1),
                date(2020, 12, 31));
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(7, lrs.get(0).getTotalDay());
        assertMoneyEquals(new BigDecimal("1370"), lrs.get(0).getTotalIncome());
        Assert.assertTrue(lrs.get(1).getName().equalsIgnoreCase("103"));
        Assert.assertEquals(6, lrs.get(1).getTotalDay());
        assertMoneyEquals(new BigDecimal("1200"), lrs.get(1).getTotalIncome());
        Assert.assertTrue(lrs.get(2).getName().equalsIgnoreCase("105"));
        Assert.assertEquals(7, lrs.get(2).getTotalDay());
        assertMoneyEquals(new BigDecimal("1050"), lrs.get(2).getTotalIncome());
        Assert.assertTrue(lrs.get(3).getName().equalsIgnoreCase("202"));
        Assert.assertEquals(4, lrs.get(3).getTotalDay());
        assertMoneyEquals(new BigDecimal("600"), lrs.get(3).getTotalIncome());
        Assert.assertTrue(lrs.get(4).getName().equalsIgnoreCase("102"));
        Assert.assertEquals(0, lrs.get(4).getTotalDay());
        assertMoneyEquals(BigDecimal.ZERO, lrs.get(4).getTotalIncome());
    }

    @Test
    public void testGetRoomStat3() {
        // Exception: no bookings in [01/07/2020, 31/12/2020]
        ArrayList<RoomStat> lrs = rsd.getRoomStat(
                date(2020, 7, 1),
                date(2020, 12, 31));
        Assert.assertNotNull(lrs);
        Assert.assertEquals(10, lrs.size());
        Assert.assertTrue(lrs.get(0).getName().equalsIgnoreCase("101"));
        Assert.assertEquals(0, lrs.get(0).getTotalDay());
        assertMoneyEquals(BigDecimal.ZERO, lrs.get(0).getTotalIncome());
    }

    @Test
    public void testRoomStatMatchesRoomDetailWithSaleoffAndUsedService() {
        runInRollbackTransaction(() -> {
            BookingDAO bd = new BookingDAO();
            Booking booking = new Booking();
            booking.setBookedDate(date(2020, 9, 1));
            booking.setSaleoff(new BigDecimal("30"));
            User creator = new User();
            creator.setId(2);
            booking.setCreator(creator);
            Client client = new Client();
            client.setId(6);
            booking.setClient(client);

            Room room = new Room();
            room.setId(2); // Room 102
            BookedRoom br = new BookedRoom();
            br.setRoom(room);
            br.setCheckin(date(2020, 9, 10));
            br.setCheckout(date(2020, 9, 13)); // 3 days * 250 = 750
            br.setPrice(new BigDecimal("250"));
            br.setSaleoff(new BigDecimal("50")); // -50 => 700
            br.setChecked(true);
            booking.getBookedRoom().add(br);
            Assert.assertTrue(bd.addBooking(booking));

            // Add used service: 2 * 10 - 5 = 15 => 700 + 15 - 30 = 685
            try (PreparedStatement ps = connection().prepareStatement(
                    "INSERT INTO tblUsedService(idbookedroom, idservice, quantity, price, saleoff) VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, br.getId());
                ps.setInt(2, 1);
                ps.setInt(3, 2);
                ps.setBigDecimal(4, new BigDecimal("10"));
                ps.setBigDecimal(5, new BigDecimal("5"));
                ps.executeUpdate();
            }

            LocalDateTime start = date(2020, 9, 1);
            LocalDateTime end = date(2020, 9, 30);

            ArrayList<RoomStat> stats = rsd.getRoomStat(start, end);
            RoomStat room102Stat = stats.stream()
                    .filter(s -> s.getId() == 2)
                    .findFirst()
                    .orElse(null);
            Assert.assertNotNull(room102Stat);

            ArrayList<Booking> details = bd.getBookingOfRoom(2, start, end);
            BigDecimal detailTotal = BigDecimal.ZERO;
            for (Booking b : details) {
                detailTotal = detailTotal.add(b.getTotal());
            }

            assertMoneyEquals(new BigDecimal("685"), room102Stat.getTotalIncome());
            assertMoneyEquals(room102Stat.getTotalIncome(), detailTotal);
        });
    }

    @Test
    public void testRoomStatWithMultipleBookingsAndServicesDoesNotDuplicateRows() {
        // Room 102 gets 2 checked-in stays; the first one has 2 used services.
        // The JOIN-based query must not count a stay once per used service.
        runInRollbackTransaction(() -> {
            BookingDAO bd = new BookingDAO();
            BookedRoom first = addCheckedInStay(bd, 2, date(2020, 9, 1), date(2020, 9, 3), "100"); // 200
            addCheckedInStay(bd, 2, date(2020, 9, 5), date(2020, 9, 6), "100"); // 100

            try (PreparedStatement ps = connection().prepareStatement(
                    "INSERT INTO tblUsedService(idbookedroom, idservice, quantity, price, saleoff) VALUES (?, ?, ?, ?, 0)")) {
                ps.setInt(1, first.getId());
                ps.setInt(2, 1);
                ps.setInt(3, 2);
                ps.setBigDecimal(4, new BigDecimal("10")); // 20
                ps.executeUpdate();
                ps.setInt(2, 2);
                ps.setInt(3, 1);
                ps.setBigDecimal(4, new BigDecimal("5")); // 5
                ps.executeUpdate();
            }

            RoomStat room102 = rsd.getRoomStat(date(2020, 9, 1), date(2020, 9, 30)).stream()
                    .filter(r -> r.getId() == 2)
                    .findFirst()
                    .orElse(null);
            Assert.assertNotNull(room102);
            Assert.assertEquals(3, room102.getTotalDay());
            assertMoneyEquals(new BigDecimal("325"), room102.getTotalIncome());
        });
    }

    private BookedRoom addCheckedInStay(BookingDAO bd, int roomId, LocalDateTime checkin, LocalDateTime checkout,
            String price) {
        Booking booking = new Booking();
        booking.setSaleoff(BigDecimal.ZERO);
        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);
        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room = new Room();
        room.setId(roomId);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setCheckin(checkin);
        br.setCheckout(checkout);
        br.setPrice(new BigDecimal(price));
        br.setSaleoff(BigDecimal.ZERO);
        br.setChecked(true);
        booking.getBookedRoom().add(br);
        Assert.assertTrue(bd.addBooking(booking));
        return br;
    }
}
