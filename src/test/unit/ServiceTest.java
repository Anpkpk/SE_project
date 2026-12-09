package test.unit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Assert;
import org.junit.Test;
import model.BookedRoom;
import model.Booking;
import model.Client;
import model.Hotel;
import model.Room;
import model.Service;
import model.User;
import service.BillService;
import service.BookingService;
import service.BusinessException;
import service.ClientService;
import service.HotelService;
import service.RoomService;
import service.ServiceService;
import service.StatService;

/**
 * Business rules enforced by the service layer. These checks run before any database access.
 */
public class ServiceTest {

    private Booking bookingWithSubtotal300() {
        Room room = new Room();
        room.setId(1);
        BookedRoom br = new BookedRoom();
        br.setRoom(room);
        br.setPrice(new BigDecimal("100"));
        br.setSaleoff(BigDecimal.ZERO);
        br.setCheckin(LocalDate.of(2020, 4, 1).atStartOfDay());
        br.setCheckout(LocalDate.of(2020, 4, 4).atStartOfDay());
        Booking booking = new Booking();
        booking.getBookedRoom().add(br);
        return booking;
    }

    @Test(expected = BusinessException.class)
    public void testConfirmBookingRejectsNegativeSaleoff() {
        new BookingService().confirmBooking(bookingWithSubtotal300(), new BigDecimal("-1"), "");
    }

    @Test
    public void testConfirmBookingRejectsSaleoffAboveSubtotal() {
        try {
            new BookingService().confirmBooking(bookingWithSubtotal300(), new BigDecimal("300.01"), "");
            Assert.fail("Expected BusinessException");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("300"));
        }
    }

    @Test(expected = BusinessException.class)
    public void testSearchFreeRoomRejectsCheckoutBeforeCheckin() {
        LocalDateTime d = LocalDate.of(2020, 4, 1).atStartOfDay();
        new RoomService().searchFreeRoom(d, d);
    }

    @Test(expected = BusinessException.class)
    public void testSearchRoomRejectsBlankKeyword() {
        new RoomService().searchRoom("   ");
    }

    @Test(expected = BusinessException.class)
    public void testUpdateRoomRejectsNegativePrice() {
        Room room = new Room();
        room.setId(1);
        room.setName("101");
        room.setType("single");
        room.setPrice(new BigDecimal("-5"));
        new RoomService().updateRoom(room);
    }

    @Test(expected = BusinessException.class)
    public void testAddClientRequiresIdCard() {
        Client client = new Client();
        client.setName("Nguyen Van A");
        new ClientService().addClient(client);
    }

    @Test(expected = BusinessException.class)
    public void testRoomStatRejectsEndBeforeStart() {
        new StatService().getRoomStat(LocalDate.of(2020, 5, 2).atStartOfDay(), LocalDate.of(2020, 5, 1).atStartOfDay());
    }

    @Test(expected = BusinessException.class)
    public void testAddClientRejectsInvalidEmail() {
        Client client = new Client();
        client.setName("Nguyen Van A");
        client.setIdCard("001200012345");
        client.setEmail("not-an-email");
        new ClientService().addClient(client);
    }

    @Test(expected = BusinessException.class)
    public void testAddClientRejectsInvalidPhone() {
        Client client = new Client();
        client.setName("Nguyen Van A");
        client.setIdCard("001200012345");
        client.setTel("abc123");
        new ClientService().addClient(client);
    }

    @Test(expected = BusinessException.class)
    public void testAddClientRejectsShortIdCard() {
        Client client = new Client();
        client.setName("Nguyen Van A");
        client.setIdCard("12");
        new ClientService().addClient(client);
    }

    @Test(expected = BusinessException.class)
    public void testHotelRejectsInvalidStarLevel() {
        Hotel hotel = new Hotel("Metropole", 6, "Ha Noi", "");
        new HotelService().addHotel(hotel);
    }

    @Test(expected = BusinessException.class)
    public void testServiceRejectsNegativePrice() {
        Service s = new Service("Spa", "hour", new BigDecimal("-10"), "");
        new ServiceService().addService(s);
    }

    @Test(expected = BusinessException.class)
    public void testUsedServiceRejectsSaleoffAboveSubtotal() {
        Service s = new Service("Breakfast", "portion", new BigDecimal("20"), "");
        s.setId(1);
        new ServiceService().addUsedService(1, s, 2, new BigDecimal("50"));
    }

    @Test(expected = BusinessException.class)
    public void testBillRejectsNonPositiveAmount() {
        Booking b = new Booking();
        b.setId(1);
        User u = new User();
        u.setId(1);
        new BillService().createBill(b, u, BigDecimal.ZERO, "Cash", "");
    }
}
