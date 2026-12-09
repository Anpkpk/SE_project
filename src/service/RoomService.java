package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import dao.RoomDAO;
import model.Room;

public class RoomService {
    private final RoomDAO roomDAO = new RoomDAO();

    public ArrayList<Room> searchRoom(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("Please enter a room name keyword!");
        }
        return roomDAO.searchRoom(key.trim());
    }

    public ArrayList<Room> searchFreeRoom(LocalDateTime checkin, LocalDateTime checkout) {
        if (checkin == null || checkout == null || !checkin.isBefore(checkout)) {
            throw new BusinessException("Check-out date must be after check-in date!");
        }
        return roomDAO.searchFreeRoom(checkin, checkout);
    }

    public void updateRoom(Room room) {
        if (isBlank(room.getName()) || isBlank(room.getType()) || room.getPrice() == null) {
            throw new BusinessException("Room name, type, and price are required!");
        }
        if (room.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Price must be a non-negative number!");
        }
        if (!roomDAO.updateRoom(room)) {
            throw new BusinessException("Failed to update the room! It may no longer exist.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
