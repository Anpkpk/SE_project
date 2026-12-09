package model;

import java.math.BigDecimal;

public class RoomStat extends Room {
    private static final long serialVersionUID = 1L;

    private int totalDay;
    private BigDecimal totalIncome = BigDecimal.ZERO;
    private float fillRate;

    public RoomStat() {
        super();
    }

    public RoomStat(String name, String type, BigDecimal price, String des, int totalDay, BigDecimal totalIncome) {
        super(name, type, price, des);
        this.totalDay = totalDay;
        this.totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
    }

    public int getTotalDay() {
        return totalDay;
    }

    public void setTotalDay(int totalDay) {
        this.totalDay = totalDay;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
    }

    public float getFillRate() {
        return fillRate;
    }

    public void setFillRate(float fillRate) {
        this.fillRate = fillRate;
    }
}
