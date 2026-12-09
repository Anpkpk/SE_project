package test.unit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Assert;
import org.junit.Test;
import model.BookedRoom;
import model.Booking;
import model.Room;
import service.BookingService;
import service.BusinessException;
import service.ClientService;
import service.RoomService;
import service.StatService;
import model.Client;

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
}
