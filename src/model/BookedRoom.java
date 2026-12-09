package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class BookedRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDateTime checkin;
    private LocalDateTime checkout;
    private BigDecimal price = BigDecimal.ZERO;
    private BigDecimal saleoff = BigDecimal.ZERO;
    private boolean isChecked;
    private String note;
    private Room room;
    private ArrayList<UsedService> listUsedService;

    public BookedRoom() {
        super();
        this.listUsedService = new ArrayList<UsedService>();
    }

    public BookedRoom(LocalDateTime checkin, LocalDateTime checkout, BigDecimal price, BigDecimal saleoff,
            boolean isChecked, Room room) {
        super();
        this.checkin = checkin;
        this.checkout = checkout;
        this.price = price != null ? price : BigDecimal.ZERO;
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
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

    public LocalDateTime getCheckin() {
        return checkin;
    }

    public void setCheckin(LocalDateTime checkin) {
        this.checkin = checkin;
    }

    public LocalDateTime getCheckout() {
        return checkout;
    }

    public void setCheckout(LocalDateTime checkout) {
        this.checkout = checkout;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price != null ? price : BigDecimal.ZERO;
    }

    public BigDecimal getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(BigDecimal saleoff) {
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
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
        long days = ChronoUnit.DAYS.between(checkin.toLocalDate(), checkout.toLocalDate());
        return days > 0 ? (int) days : 0;
    }

    /**
     * Calculate total amount for this booked room (room charge + used services - saleoff).
     */
    public BigDecimal getTotal() {
        BigDecimal total = price.multiply(BigDecimal.valueOf(getTotalDay())).subtract(saleoff);
        if (listUsedService != null) {
            for (UsedService us : listUsedService) {
                total = total.add(us.getTotal());
            }
        }
        return total;
    }
}
