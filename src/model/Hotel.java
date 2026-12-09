package model;

import java.io.Serializable;
import java.util.ArrayList;

public class Hotel implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int starLevel;
    private String address;
    private String des;
    private ArrayList<Room> listRoom;

    public Hotel() {
        super();
        this.listRoom = new ArrayList<Room>();
    }

    public Hotel(String name, int starLevel, String address, String des) {
        super();
        this.name = name;
        this.starLevel = starLevel;
        this.address = address;
        this.des = des;
        this.listRoom = new ArrayList<Room>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStarLevel() {
        return starLevel;
    }

    public void setStarLevel(int starLevel) {
        this.starLevel = starLevel;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDes() {
        return des;
    }

    public void setDes(String des) {
        this.des = des;
    }

    public ArrayList<Room> getListRoom() {
        return listRoom;
    }

    public void setListRoom(ArrayList<Room> listRoom) {
        this.listRoom = listRoom;
    }
}
