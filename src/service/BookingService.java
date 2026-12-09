package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import dao.BookingDAO;
import model.Booking;

public class BookingService {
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
    }

    public ArrayList<Booking> getBookingOfRoom(int roomId, LocalDateTime startDate, LocalDateTime endDate) {
        return bookingDAO.getBookingOfRoom(roomId, startDate, endDate);
    }

    public ArrayList<Booking> searchBookings(String keyword) {
        return bookingDAO.searchBookings(keyword);
    }

    public void checkInBookedRoom(int bookedRoomId) {
        if (!bookingDAO.checkInBookedRoom(bookedRoomId)) {
            throw new BusinessException("This room is already checked in or no longer exists.");
        }
    }

    public void checkInBooking(int bookingId) {
        if (!bookingDAO.checkInBooking(bookingId)) {
            throw new BusinessException("All rooms in this booking are already checked in.");
        }
    }

    public void cancelBooking(int bookingId) {
        if (!bookingDAO.cancelBooking(bookingId)) {
            throw new BusinessException("Cannot cancel booking! It may already be checked in or have payment bills.");
        }
    }
}
