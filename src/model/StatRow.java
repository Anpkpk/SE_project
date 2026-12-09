package model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Generic statistics row DTO used by service, client, income-period, and hotel reports.
 */
public class StatRow implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String label;
    private String subLabel;
    private int countMetric;
    private double rateMetric;
    private BigDecimal revenue;

    public StatRow() {
        this.revenue = BigDecimal.ZERO;
    }

    public StatRow(int id, String label, String subLabel, int countMetric, double rateMetric, BigDecimal revenue) {
        this.id = id;
        this.label = label;
        this.subLabel = subLabel;
        this.countMetric = countMetric;
        this.rateMetric = rateMetric;
        this.revenue = revenue != null ? revenue : BigDecimal.ZERO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getSubLabel() {
        return subLabel;
    }

    public void setSubLabel(String subLabel) {
        this.subLabel = subLabel;
    }

    public int getCountMetric() {
        return countMetric;
    }

    public void setCountMetric(int countMetric) {
        this.countMetric = countMetric;
    }

    public double getRateMetric() {
        return rateMetric;
    }

    public void setRateMetric(double rateMetric) {
        this.rateMetric = rateMetric;
    }

    public BigDecimal getRevenue() {
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue != null ? revenue : BigDecimal.ZERO;
    }
}
