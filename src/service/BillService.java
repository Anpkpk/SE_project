package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.BillDAO;
import model.Bill;
import model.Booking;
import model.User;

public class BillService {
    private static final Logger LOG = LoggerFactory.getLogger(BillService.class);
    private final BillDAO billDAO = new BillDAO();

    public ArrayList<Bill> getBillsByBooking(int bookingId) {
        return billDAO.getBillByBooking(bookingId);
    }

    public BigDecimal getTotalPaid(int bookingId) {
        BigDecimal paid = BigDecimal.ZERO;
        for (Bill bill : billDAO.getBillByBooking(bookingId)) {
            if (bill.getAmount() != null) {
                paid = paid.add(bill.getAmount());
            }
        }
        return paid;
    }

    public Bill createBill(Booking booking, User creator, BigDecimal amount, String paymentType, String note) {
        if (booking == null || booking.getId() <= 0) {
            throw new BusinessException("Invalid booking!");
        }
        if (creator == null || creator.getId() <= 0) {
            throw new BusinessException("Invalid staff account!");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Payment amount must be greater than 0!");
        }
        if (paymentType == null || paymentType.trim().isEmpty()) {
            throw new BusinessException("Please select a payment method!");
        }
        Bill bill = new Bill();
        bill.setBooking(booking);
        bill.setCreator(creator);
        bill.setPaymentDate(LocalDateTime.now());
        bill.setAmount(amount);
        bill.setPaymentType(paymentType.trim());
        bill.setNote(note != null ? note.trim() : "");
        if (!billDAO.addBill(bill)) {
            throw new BusinessException("Failed to create payment bill!");
        }
        LOG.info("Bill for booking #{} saved: amount={}, method={}", booking.getId(), amount, bill.getPaymentType());
        return bill;
    }
}
