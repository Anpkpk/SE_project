package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import model.RoomStat;

public class RoomStatDAO extends DAO {

    public RoomStatDAO() {
        super();
    }

    /**
     * Get revenue and occupied-day statistics for all rooms in [startDate, endDate],
     * sorted by total income descending, then total days descending.
     *
     * @param startDate start of statistic period
     * @param endDate   end of statistic period
     * @return list of RoomStat entries for all rooms
     * @throws DataAccessException on database errors
     */
    public ArrayList<RoomStat> getRoomStat(LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<RoomStat> result = new ArrayList<RoomStat>();
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        // One pass over tblBookedRoom (LEFT JOIN + GROUP BY).
        // Booking-level saleoff is divided by the number of checked-in rooms in that booking,
        // and one-time discounts/services are counted only in the period containing check-in.
        String sql = "SELECT a.id, a.name, a.type, a.price, a.des, "
                + "COALESCE(SUM(DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?))), 0) AS days, "
                + "COALESCE(SUM("
                + "    DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?)) * b.price "
                + "    - CASE WHEN b.checkin >= ? THEN COALESCE(b.saleoff, 0) ELSE 0 END "
                + "    - CASE WHEN b.checkin >= ? THEN COALESCE(bk.saleoff, 0) / NULLIF(rc.room_cnt, 0) ELSE 0 END "
                + "    + CASE WHEN b.checkin >= ? THEN COALESCE(us.total, 0) ELSE 0 END"
                + "), 0) AS income "
                + "FROM tblRoom a "
                + "LEFT JOIN tblBookedRoom b ON b.idroom = a.id AND b.ischeckin = 1 "
                + "    AND b.checkout > ? AND b.checkin < ? "
                + "LEFT JOIN tblBooking bk ON bk.id = b.idbooking "
                + "LEFT JOIN (SELECT idbooking, COUNT(*) AS room_cnt "
                + "           FROM tblBookedRoom WHERE ischeckin = 1 GROUP BY idbooking) rc ON rc.idbooking = b.idbooking "
                + "LEFT JOIN (SELECT idbookedroom, SUM(price * quantity - COALESCE(saleoff, 0)) AS total "
                + "           FROM tblUsedService GROUP BY idbookedroom) us ON us.idbookedroom = b.id "
                + "GROUP BY a.id, a.name, a.type, a.price, a.des "
                + "ORDER BY income DESC, days DESC, a.id ASC";
        Timestamp startTs = Timestamp.valueOf(startDate);
        Timestamp endTs = Timestamp.valueOf(endDate);
        long periodDays = calculatePeriodDays(startDate, endDate);

        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, endTs);
            ps.setTimestamp(2, startTs);
            ps.setTimestamp(3, endTs);
            ps.setTimestamp(4, startTs);
            ps.setTimestamp(5, startTs);
            ps.setTimestamp(6, startTs);
            ps.setTimestamp(7, startTs);
            ps.setTimestamp(8, startTs);
            ps.setTimestamp(9, endTs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RoomStat r = new RoomStat();
                    r.setId(rs.getInt("id"));
                    r.setName(rs.getString("name"));
                    r.setType(rs.getString("type"));
                    r.setPrice(rs.getBigDecimal("price"));
                    r.setDes(rs.getString("des"));
                    int totalDay = rs.getInt("days");
                    r.setTotalDay(totalDay);
                    BigDecimal income = rs.getBigDecimal("income");
                    r.setTotalIncome(income != null ? income : BigDecimal.ZERO);
                    if (periodDays > 0) {
                        r.setFillRate((float) totalDay * 100f / (float) periodDays);
                    }
                    result.add(r);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute room statistics from " + startDate + " to " + endDate, e);
        }
        return result;
    }

    private long calculatePeriodDays(LocalDateTime startDate, LocalDateTime endDate) {
        return ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
    }
}