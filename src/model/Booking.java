package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Date bookedDate;
    private float saleoff;
    private String note;
    private Client client;
    private User creator;
    private ArrayList<BookedRoom> bookedRoom;

    public Booking() {
        super();
        this.bookedRoom = new ArrayList<BookedRoom>();
    }

    public Booking(Date bookedDate, float saleoff, String note, Client client, User creator) {
        super();
        this.bookedDate = bookedDate;
        this.saleoff = saleoff;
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

    public Date getBookedDate() {
        return bookedDate;
    }

    public void setBookedDate(Date bookedDate) {
        this.bookedDate = bookedDate;
    }

    public float getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(float saleoff) {
        this.saleoff = saleoff;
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
     * Calculate total amount of this booking across all booked rooms minus booking-level saleoff.
     */
    public float getTotal() {
        float total = 0f;
        if (bookedRoom != null) {
            for (BookedRoom br : bookedRoom) {
                total += br.getTotal();
            }
        }
        return total - saleoff;
    }
}
