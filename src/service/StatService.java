package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.RoomStatDAO;
import dao.StatDAO;
import model.RoomStat;
import model.StatRow;

public class StatService {
    private static final Logger LOG = LoggerFactory.getLogger(StatService.class);
    private final RoomStatDAO roomStatDAO = new RoomStatDAO();
    private final StatDAO statDAO = new StatDAO();

    public ArrayList<RoomStat> getRoomStat(LocalDateTime startDate, LocalDateTime endDate) {
        return getRoomStat(startDate, endDate, "By revenue");
    }

    public ArrayList<RoomStat> getRoomStat(LocalDateTime startDate, LocalDateTime endDate, String sortType) {
        validateRange(startDate, endDate);
        ArrayList<RoomStat> stats = roomStatDAO.getRoomStat(startDate, endDate);
        if ("By occupied days".equalsIgnoreCase(sortType)) {
            stats.sort(Comparator.comparingInt(RoomStat::getTotalDay).reversed()
                    .thenComparing(RoomStat::getTotalIncome, Comparator.reverseOrder()));
        } else if ("By fill rate".equalsIgnoreCase(sortType)) {
            stats.sort(Comparator.comparingDouble(RoomStat::getFillRate).reversed()
                    .thenComparing(RoomStat::getTotalIncome, Comparator.reverseOrder()));
        }
        if (!stats.isEmpty()) {
            RoomStat top = stats.get(0);
            LOG.info("Room stat {} -> {} ({}): {} room(s), top={} income={} days={}", startDate, endDate, sortType,
                    stats.size(), top.getName(), top.getTotalIncome(), top.getTotalDay());
        }
        return stats;
    }

    public ArrayList<StatRow> getServiceStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByQuantity) {
        validateRange(startDate, endDate);
        return statDAO.getServiceStat(startDate, endDate, sortByQuantity);
    }

    public ArrayList<StatRow> getClientStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByStays) {
        validateRange(startDate, endDate);
        return statDAO.getClientStat(startDate, endDate, sortByStays);
    }

    public ArrayList<StatRow> getIncomeByPeriod(LocalDateTime startDate, LocalDateTime endDate, String granularity) {
        validateRange(startDate, endDate);
        return statDAO.getIncomeByPeriod(startDate, endDate, granularity);
    }

    public ArrayList<StatRow> getHotelStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByFillRate) {
        validateRange(startDate, endDate);
        return statDAO.getHotelStat(startDate, endDate, sortByFillRate);
    }

    private void validateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            throw new BusinessException("End date must be after start date!");
        }
    }
}
