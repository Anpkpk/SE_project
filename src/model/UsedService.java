package model;

import java.io.Serializable;

public class UsedService implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Service service;
    private float price;
    private int quantity;
    private float saleoff;

    public UsedService() {
        super();
    }

    public UsedService(Service service, float price, int quantity, float saleoff) {
        super();
        this.service = service;
        this.price = price;
        this.quantity = quantity;
        this.saleoff = saleoff;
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

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getSaleoff() {
        return saleoff;
    }

    public void setSaleoff(float saleoff) {
        this.saleoff = saleoff;
    }

    public float getTotal() {
        return price * quantity - saleoff;
    }
}
