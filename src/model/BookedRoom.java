package model;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;

public class BookedRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Date checkin;
    private Date checkout;
    private float price;
    private float saleoff;
    private boolean isChecked;
    private String note;
    private Room room;
    private ArrayList<UsedService> listUsedService;

    public BookedRoom() {
        super();
        this.listUsedService = new ArrayList<UsedService>();
    }

    public BookedRoom(Date checkin, Date checkout, float price, float saleoff, boolean isChecked, Room room) {
        super();
        this.checkin = checkin;
        this.checkout = checkout;
        this.price = price;
        this.saleoff = saleoff;
        this.isChecked = isChecked;
        this.room = room;
        this.listUsedService = new ArrayList<UsedService>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getCheckin() {
        return checkin;
    }

    public void setCheckin(Date checkin) {
        this.checkin = checkin;
    }

    public Date getCheckout() {
        return checkout;
    }

    public void setCheckout(Date checkout) {
        this.checkout = checkout;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public float getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(float saleoff) {
        this.saleoff = saleoff;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean isChecked) {
        this.isChecked = isChecked;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public ArrayList<UsedService> getListUsedService() {
        return listUsedService;
    }

    public void setListUsedService(ArrayList<UsedService> listUsedService) {
        this.listUsedService = listUsedService;
    }

    /**
     * Calculate number of stay days between checkin and checkout.
     */
    public int getTotalDay() {
        if (checkin == null || checkout == null) {
            return 0;
        }
        LocalDate start = Instant.ofEpochMilli(checkin.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate end = Instant.ofEpochMilli(checkout.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        long days = ChronoUnit.DAYS.between(start, end);
        return days > 0 ? (int) days : 0;
    }

    /**
     * Calculate total amount for this booked room (room charge + used services - saleoff).
     */
    public float getTotal() {
        float total = getTotalDay() * price - saleoff;
        if (listUsedService != null) {
            for (UsedService us : listUsedService) {
                total += us.getTotal();
            }
        }
        return total;
    }
}
