package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.RoomDAO;
import model.Room;

public class RoomService {
    private static final Logger LOG = LoggerFactory.getLogger(RoomService.class);
    private final RoomDAO roomDAO = new RoomDAO();

    public ArrayList<Room> getAllRooms() {
        return roomDAO.getAllRooms();
    }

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
        ArrayList<Room> rooms = roomDAO.searchFreeRoom(checkin, checkout);
        LOG.info("Free rooms {} -> {}: {} room(s)", checkin, checkout, rooms.size());
        return rooms;
    }

    public void addRoom(Room room) {
        validateRoom(room);
        if (!roomDAO.addRoom(room)) {
            throw new BusinessException("Failed to add the room!");
        }
    }

    public void updateRoom(Room room) {
        validateRoom(room);
        if (!roomDAO.updateRoom(room)) {
            throw new BusinessException("Failed to update the room! It may no longer exist.");
        }
        LOG.info("Room id={} updated: name={}, type={}, price={}", room.getId(), room.getName(), room.getType(),
                room.getPrice());
    }

    public void deleteRoom(int roomId) {
        if (roomId <= 0) {
            throw new BusinessException("Invalid room selected!");
        }
        if (!roomDAO.deleteRoom(roomId)) {
            throw new BusinessException("Cannot delete this room because it has existing booking records.");
        }
    }

    private void validateRoom(Room room) {
        if (room == null || isBlank(room.getName()) || isBlank(room.getType()) || room.getPrice() == null) {
            throw new BusinessException("Room name, type, and price are required!");
        }
        if (room.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Price must be a non-negative number!");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
