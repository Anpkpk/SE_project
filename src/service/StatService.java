package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import dao.RoomStatDAO;
import model.RoomStat;

public class StatService {
    private final RoomStatDAO roomStatDAO = new RoomStatDAO();

    public ArrayList<RoomStat> getRoomStat(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            throw new BusinessException("End date must be after start date!");
        }
        return roomStatDAO.getRoomStat(startDate, endDate);
    }
}
