package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class UsedService implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Service service;
    private BigDecimal price = BigDecimal.ZERO;
    private int quantity;
    private BigDecimal saleoff = BigDecimal.ZERO;

    public UsedService() {
        super();
    }

    public UsedService(Service service, BigDecimal price, int quantity, BigDecimal saleoff) {
        super();
        this.service = service;
        this.price = price != null ? price : BigDecimal.ZERO;
        this.quantity = quantity;
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price != null ? price : BigDecimal.ZERO;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(BigDecimal saleoff) {
        this.saleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
    }

    public BigDecimal getTotal() {
        return price.multiply(BigDecimal.valueOf(quantity)).subtract(saleoff);
    }
}
