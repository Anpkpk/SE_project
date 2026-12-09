package model;

public class RoomStat extends Room {
    private static final long serialVersionUID = 1L;

    private int totalDay;
    private float totalIncome;
    private float fillRate;

    public RoomStat() {
        super();
    }

    public RoomStat(String name, String type, float price, String des, int totalDay, float totalIncome) {
        super(name, type, price, des);
        this.totalDay = totalDay;
        this.totalIncome = totalIncome;
    }

    public int getTotalDay() {
        return totalDay;
    }

    public void setTotalDay(int totalDay) {
        this.totalDay = totalDay;
    }

    public float getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(float totalIncome) {
        this.totalIncome = totalIncome;
    }

    public float getFillRate() {
        return fillRate;
    }

    public void setFillRate(float fillRate) {
        this.fillRate = fillRate;
    }
}
