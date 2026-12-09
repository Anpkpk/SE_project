package test.unit;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.Assert;
import org.junit.Test;
import dao.BookingDAO;
import dao.DAO;
import dao.RoomDAO;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Room;
import model.User;

public class BookingDaoTest {

    @Test
    public void testAddBooking1() {
        // Exception: room 1 is already booked during 30/04 - 02/05/2020
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room = new Room();
        room.setId(1);

        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(200);
        br.setSaleoff(0);
        br.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        br.setCheckout(new GregorianCalendar(2020, Calendar.MAY, 1).getTime());
        booking.getBookedRoom().add(br);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertFalse(bd.addBooking(booking));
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

    @Test
    public void testAddBooking2() {
        // Exception: same room booked twice in overlapping periods within one booking
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room = new Room();
        room.setId(1);

        BookedRoom br1 = new BookedRoom();
        br1.setRoom(room);
        br1.setChecked(false);
        br1.setPrice(200);
        br1.setSaleoff(0);
        br1.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br1.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br1);

        BookedRoom br2 = new BookedRoom();
        br2.setRoom(room);
        br2.setChecked(false);
        br2.setPrice(200);
        br2.setSaleoff(0);
        br2.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 26).getTime());
        br2.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br2);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertFalse(bd.addBooking(booking));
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

    @Test
    public void testAddBooking3() {
        // Standard: 1 free room booked successfully
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room = new Room();
        room.setId(1);

        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(200);
        br.setSaleoff(0);
        br.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    new GregorianCalendar(2020, Calendar.APRIL, 24).getTime(),
                    new GregorianCalendar(2020, Calendar.APRIL, 27).getTime());
            Assert.assertNotNull(fr);
            for (Room r : fr) {
                Assert.assertFalse(r.getId() == 1);
            }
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

    @Test
    public void testAddBooking4() {
        // Standard: 2 free rooms booked in a single transaction
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room1 = new Room();
        room1.setId(1);
        BookedRoom br1 = new BookedRoom();
        br1.setRoom(room1);
        br1.setChecked(false);
        br1.setPrice(200);
        br1.setSaleoff(0);
        br1.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br1.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br1);

        Room room2 = new Room();
        room2.setId(5);
        BookedRoom br2 = new BookedRoom();
        br2.setRoom(room2);
        br2.setChecked(false);
        br2.setPrice(200);
        br2.setSaleoff(0);
        br2.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br2.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br2);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertTrue(bd.addBooking(booking));
            RoomDAO rd = new RoomDAO();
            ArrayList<Room> fr = rd.searchFreeRoom(
                    new GregorianCalendar(2020, Calendar.APRIL, 24).getTime(),
                    new GregorianCalendar(2020, Calendar.APRIL, 27).getTime());
            Assert.assertNotNull(fr);
            for (Room r : fr) {
                Assert.assertFalse(r.getId() == 1);
                Assert.assertFalse(r.getId() == 5);
            }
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

    @Test
    public void testAddBookingInvalidClient() {
        // Exception: client does not exist in DB
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(9999);
        booking.setClient(client);

        Room room = new Room();
        room.setId(1);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(200);
        br.setSaleoff(0);
        br.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertFalse(bd.addBooking(booking));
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

    @Test
    public void testAddBookingInvalidRoom() {
        // Exception: room does not exist in DB
        Booking booking = new Booking();
        booking.setSaleoff(0);
        booking.setBookedDate(new GregorianCalendar(2020, Calendar.APRIL, 20).getTime());

        User creator = new User();
        creator.setId(2);
        booking.setCreator(creator);

        Client client = new Client();
        client.setId(6);
        booking.setClient(client);

        Room room = new Room();
        room.setId(9999);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setChecked(false);
        br.setPrice(200);
        br.setSaleoff(0);
        br.setCheckin(new GregorianCalendar(2020, Calendar.APRIL, 25).getTime());
        br.setCheckout(new GregorianCalendar(2020, Calendar.APRIL, 28).getTime());
        booking.getBookedRoom().add(br);

        BookingDAO bd = new BookingDAO();
        Connection con = DAO.con;
        try {
            con.setAutoCommit(false);
            Assert.assertFalse(bd.addBooking(booking));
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

    @Test
    public void testGetBillofRoom1() {
        // Standard: 1 booked, startDate < checkin < checkout < endDate
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.MAY, 4).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 11).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(950f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom2() {
        // Standard: 1 booked, checkin < startDate < checkout < endDate
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.MAY, 7).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 11).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(570f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom3() {
        // Standard: 1 booked, startDate < checkin < endDate < checkout
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.MAY, 4).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 7).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
        Assert.assertNotNull(lbk);
        Assert.assertEquals(1, lbk.size());
        Assert.assertEquals(380f, lbk.get(0).getTotal(), 0.00001f);
        Assert.assertEquals("Tom", lbk.get(0).getClient().getName());
    }

    @Test
    public void testGetBillofRoom4() {
        // Standard: 2 bookings within [startDate, endDate]
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.APRIL, 28).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 11).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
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
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.MAY, 10).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.MAY, 11).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }

    @Test
    public void testGetBillofRoom6() {
        // Exception: 0 bookings (startDate < endDate <= checkin < checkout)
        BookingDAO bd = new BookingDAO();
        Date startDate = new GregorianCalendar(2020, Calendar.APRIL, 1).getTime();
        Date endDate = new GregorianCalendar(2020, Calendar.APRIL, 29).getTime();
        ArrayList<Booking> lbk = bd.getBookingOfRoom(1, startDate, endDate);
        Assert.assertNotNull(lbk);
        Assert.assertEquals(0, lbk.size());
    }
}
