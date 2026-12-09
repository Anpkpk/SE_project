package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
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
    public ArrayList<RoomStat> getRoomStat(Date startDate, Date endDate) {
        ArrayList<RoomStat> result = new ArrayList<RoomStat>();
        if (con == null || startDate == null || endDate == null || !startDate.before(endDate)) {
            return result;
        }
        String sql = "SELECT a.id, a.name, a.type, a.price, a.des, "
                + "COALESCE((SELECT SUM(DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?))) "
                + "          FROM tblBookedRoom b "
                + "          WHERE b.idroom = a.id AND b.checkout > ? AND b.checkin < ? AND b.ischeckin = 1 "
                + "          GROUP BY b.idroom), 0) AS days, "
                + "COALESCE((SELECT SUM(DATEDIFF(LEAST(b.checkout, ?), GREATEST(b.checkin, ?)) * b.price) "
                + "          FROM tblBookedRoom b "
                + "          WHERE b.idroom = a.id AND b.checkout > ? AND b.checkin < ? AND b.ischeckin = 1 "
                + "          GROUP BY b.idroom), 0) AS income "
                + "FROM tblRoom a "
                + "ORDER BY income DESC, days DESC, a.id ASC";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long periodDays = calculatePeriodDays(startDate, endDate);

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sdf.format(endDate));
            ps.setString(2, sdf.format(startDate));
            ps.setString(3, sdf.format(startDate));
            ps.setString(4, sdf.format(endDate));
            ps.setString(5, sdf.format(endDate));
            ps.setString(6, sdf.format(startDate));
            ps.setString(7, sdf.format(startDate));
            ps.setString(8, sdf.format(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RoomStat r = new RoomStat();
                    r.setId(rs.getInt("id"));
                    r.setName(rs.getString("name"));
                    r.setType(rs.getString("type"));
                    r.setPrice(rs.getFloat("price"));
                    r.setDes(rs.getString("des"));
                    int totalDay = rs.getInt("days");
                    r.setTotalDay(totalDay);
                    r.setTotalIncome(rs.getFloat("income"));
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

    private long calculatePeriodDays(Date startDate, Date endDate) {
        LocalDate start = Instant.ofEpochMilli(startDate.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate end = Instant.ofEpochMilli(endDate.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        return ChronoUnit.DAYS.between(start, end);
    }
}
