package dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
     */
    public ArrayList<RoomStat> getRoomStat(LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<RoomStat> result = new ArrayList<RoomStat>();
        if (con == null || startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String sql = "SELECT a.id, a.name, a.type, a.price, a.des, "
                + "COALESCE((SELECT SUM(DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?))) "
                + "          FROM tblBookedRoom b "
                + "          WHERE b.idroom = a.id AND b.checkout > ? AND b.checkin < ? AND b.ischeckin = 1), 0) AS days, "
                + "COALESCE((SELECT SUM("
                + "            DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?)) * b.price "
                + "            - COALESCE(b.saleoff, 0) "
                + "            - COALESCE(bk.saleoff, 0) "
                + "            + COALESCE((SELECT SUM(us.price * us.quantity - COALESCE(us.saleoff, 0)) "
                + "                        FROM tblUsedService us "
                + "                        WHERE us.idbookedroom = b.id), 0)"
                + "          ) "
                + "          FROM tblBookedRoom b "
                + "          JOIN tblBooking bk ON bk.id = b.idbooking "
                + "          WHERE b.idroom = a.id AND b.checkout > ? AND b.checkin < ? AND b.ischeckin = 1), 0) AS income "
                + "FROM tblRoom a "
                + "ORDER BY income DESC, days DESC, a.id ASC";
        Timestamp startTs = Timestamp.valueOf(startDate);
        Timestamp endTs = Timestamp.valueOf(endDate);
        long periodDays = calculatePeriodDays(startDate, endDate);

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, endTs);
            ps.setTimestamp(2, startTs);
            ps.setTimestamp(3, startTs);
            ps.setTimestamp(4, endTs);
            ps.setTimestamp(5, endTs);
            ps.setTimestamp(6, startTs);
            ps.setTimestamp(7, startTs);
            ps.setTimestamp(8, endTs);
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
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private long calculatePeriodDays(LocalDateTime startDate, LocalDateTime endDate) {
        return ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
    }
}
