package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.BookingDAO;
import model.Booking;

public class BookingService {
    private static final Logger LOG = LoggerFactory.getLogger(BookingService.class);
    private final BookingDAO bookingDAO = new BookingDAO();

    /**
     * Apply the booking-level sale-off and note, then save the booking with its rooms.
     *
     * @throws BusinessException if the sale-off is out of [0, subtotal] or a room is no longer available
     */
    public void confirmBooking(Booking booking, BigDecimal saleoff, String note) {
        BigDecimal subtotal = booking.getSubtotal();
        if (saleoff.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Sale-off cannot be negative!");
        }
        if (saleoff.compareTo(subtotal) > 0) {
            throw new BusinessException("Sale-off cannot exceed total (" + subtotal.toPlainString() + ")!");
        }
        booking.setSaleoff(saleoff);
        booking.setNote(note);
        if (!bookingDAO.addBooking(booking)) {
            throw new BusinessException("Booking failed! One or more selected rooms may no longer be available.");
        }
        LOG.info("Booking #{} saved: {} room(s), client id={}, sale-off={}, total={}", booking.getId(),
                booking.getBookedRoom().size(), booking.getClient().getId(), saleoff, booking.getTotal());
    }

    public ArrayList<Booking> getBookingOfRoom(int roomId, LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<Booking> bookings = bookingDAO.getBookingOfRoom(roomId, startDate, endDate);
        BigDecimal total = BigDecimal.ZERO;
        for (Booking b : bookings) {
            total = total.add(b.getTotal());
        }
        LOG.info("Room id={} detail {} -> {}: {} stay(s), total={}", roomId, startDate, endDate, bookings.size(), total);
        return bookings;
    }

    public ArrayList<Booking> searchBookings(String keyword) {
        return bookingDAO.searchBookings(keyword);
    }

    public void checkInBookedRoom(int bookedRoomId) {
        if (!bookingDAO.checkInBookedRoom(bookedRoomId)) {
            throw new BusinessException("This room is already checked in or no longer exists.");
        }
        LOG.info("Booked room id={} checked in", bookedRoomId);
    }

    public void checkInBooking(int bookingId) {
        if (!bookingDAO.checkInBooking(bookingId)) {
            throw new BusinessException("All rooms in this booking are already checked in.");
        }
        LOG.info("Booking #{} checked in (all rooms)", bookingId);
    }

    public void cancelBooking(int bookingId) {
        if (!bookingDAO.cancelBooking(bookingId)) {
            throw new BusinessException("Cannot cancel booking! It may already be checked in or have payment bills.");
        }
        LOG.info("Booking #{} cancelled", bookingId);
    }
}
