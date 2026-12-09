package service;

import java.util.ArrayList;
import dao.HotelDAO;
import model.Hotel;

public class HotelService {
    private final HotelDAO hotelDAO = new HotelDAO();

    public ArrayList<Hotel> getAllHotels() {
        return hotelDAO.getAllHotels();
    }

    public void addHotel(Hotel hotel) {
        validate(hotel);
        if (!hotelDAO.addHotel(hotel)) {
            throw new BusinessException("Failed to add hotel!");
        }
    }

    public void updateHotel(Hotel hotel) {
        if (hotel == null || hotel.getId() <= 0) {
            throw new BusinessException("Invalid hotel selected!");
        }
        validate(hotel);
        if (!hotelDAO.updateHotel(hotel)) {
            throw new BusinessException("Failed to update hotel! It may no longer exist.");
        }
    }

    private void validate(Hotel hotel) {
        if (hotel == null || hotel.getName() == null || hotel.getName().trim().isEmpty()) {
            throw new BusinessException("Hotel name is required!");
        }
        if (hotel.getStarLevel() < 1 || hotel.getStarLevel() > 5) {
            throw new BusinessException("Star rating must be between 1 and 5!");
        }
    }
}
