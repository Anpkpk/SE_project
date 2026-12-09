package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDateTime paymentDate;
    private BigDecimal amount = BigDecimal.ZERO;
    private String paymentType;
    private String note;
    private User creator;
    private Booking booking;

    public Bill() {
        super();
    }

    public Bill(LocalDateTime paymentDate, BigDecimal amount, String paymentType, String note, User creator,
            Booking booking) {
        super();
        this.paymentDate = paymentDate;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.paymentType = paymentType;
        this.note = note;
        this.creator = creator;
        this.booking = booking;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount : BigDecimal.ZERO;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
