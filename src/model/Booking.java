package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDateTime bookedDate;
    private BigDecimal saleoff = BigDecimal.ZERO;
    private String note;
    private Client client;
    private User creator;
    private ArrayList<BookedRoom> bookedRoom;

    public Booking() {
        super();
        this.bookedRoom = new ArrayList<BookedRoom>();
    }

    public Booking(LocalDateTime bookedDate, BigDecimal saleoff, String note, Client client, User creator) {
        super();
        this.bookedDate = bookedDate;
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
        this.note = note;
        this.client = client;
        this.creator = creator;
        this.bookedRoom = new ArrayList<BookedRoom>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getBookedDate() {
        return bookedDate;
    }

    public void setBookedDate(LocalDateTime bookedDate) {
        this.bookedDate = bookedDate;
    }

    public BigDecimal getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(BigDecimal saleoff) {
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public ArrayList<BookedRoom> getBookedRoom() {
        return bookedRoom;
    }

    public void setBookedRoom(ArrayList<BookedRoom> bookedRoom) {
        this.bookedRoom = bookedRoom;
    }

    /**
     * Calculate total amount of all booked rooms before booking-level saleoff.
     */
    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        if (bookedRoom != null) {
            for (BookedRoom br : bookedRoom) {
                total = total.add(br.getTotal());
            }
        }
        return total;
    }

    /**
     * Calculate total amount of this booking across all booked rooms minus booking-level saleoff.
     */
    public BigDecimal getTotal() {
        return getSubtotal().subtract(saleoff);
    }
}
