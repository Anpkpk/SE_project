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
import model.StatRow;

/**
 * Queries for Service, Client, Income-by-period, and Hotel statistics.
 */
public class StatDAO extends DAO {

    public StatDAO() {
        super();
    }

    public ArrayList<StatRow> getServiceStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByQuantity) {
        ArrayList<StatRow> result = new ArrayList<StatRow>();
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String orderBy = sortByQuantity ? "total_qty DESC, revenue DESC, s.id ASC"
                : "revenue DESC, total_qty DESC, s.id ASC";
        String sql = "SELECT s.id, s.name, COALESCE(s.unity, '') AS unity, "
                + "COALESCE(SUM(us.quantity), 0) AS total_qty, "
                + "COALESCE(SUM(us.price * us.quantity - COALESCE(us.saleoff, 0)), 0) AS revenue "
                + "FROM tblService s "
                + "LEFT JOIN tblUsedService us ON us.idservice = s.id "
                + "LEFT JOIN tblBookedRoom br ON br.id = us.idbookedroom "
                + "    AND br.ischeckin = 1 AND br.checkout > ? AND br.checkin < ? "
                + "WHERE us.id IS NULL OR br.id IS NOT NULL "
                + "GROUP BY s.id, s.name, s.unity "
                + "ORDER BY " + orderBy;

        // Safer query: filter booked rooms inside the subquery so services with 0 usage in period still appear cleanly
        sql = "SELECT s.id, s.name, COALESCE(s.unity, '') AS unity, "
                + "COALESCE(agg.total_qty, 0) AS total_qty, "
                + "COALESCE(agg.revenue, 0) AS revenue "
                + "FROM tblService s "
                + "LEFT JOIN ("
                + "    SELECT us.idservice, SUM(us.quantity) AS total_qty, "
                + "           SUM(us.price * us.quantity - COALESCE(us.saleoff, 0)) AS revenue "
                + "    FROM tblUsedService us "
                + "    JOIN tblBookedRoom br ON br.id = us.idbookedroom "
                + "    WHERE br.ischeckin = 1 AND br.checkout > ? AND br.checkin < ? "
                + "    GROUP BY us.idservice"
                + ") agg ON agg.idservice = s.id "
                + "ORDER BY " + orderBy;

        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new StatRow(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("unity"),
                            rs.getInt("total_qty"),
                            0,
                            rs.getBigDecimal("revenue")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute service statistics", e);
        }
        return result;
    }

    public ArrayList<StatRow> getClientStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByStays) {
        ArrayList<StatRow> result = new ArrayList<StatRow>();
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String orderBy = sortByStays ? "stays DESC, revenue DESC, c.id ASC"
                : "revenue DESC, stays DESC, c.id ASC";
        String sql = "SELECT c.id, c.name, COALESCE(c.tel, '') AS tel, "
                + "COUNT(DISTINCT bk.id) AS stays, "
                + "COALESCE(SUM("
                + "    DATEDIFF(LEAST(br.checkout, ?), GREATEST(br.checkin, ?)) * br.price "
                + "    - COALESCE(br.saleoff, 0) "
                + "    + COALESCE(us.total, 0)"
                + "), 0) - COALESCE(SUM(DISTINCT bk.saleoff), 0) AS revenue "
                + "FROM tblClient c "
                + "LEFT JOIN tblBooking bk ON bk.idclient = c.id "
                + "LEFT JOIN tblBookedRoom br ON br.idbooking = bk.id AND br.ischeckin = 1 "
                + "    AND br.checkout > ? AND br.checkin < ? "
                + "LEFT JOIN (SELECT idbookedroom, SUM(price * quantity - COALESCE(saleoff, 0)) AS total "
                + "           FROM tblUsedService GROUP BY idbookedroom) us ON us.idbookedroom = br.id "
                + "WHERE br.id IS NOT NULL "
                + "GROUP BY c.id, c.name, c.tel "
                + "ORDER BY " + orderBy;

        Timestamp startTs = Timestamp.valueOf(startDate);
        Timestamp endTs = Timestamp.valueOf(endDate);
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, endTs);
            ps.setTimestamp(2, startTs);
            ps.setTimestamp(3, startTs);
            ps.setTimestamp(4, endTs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal rev = rs.getBigDecimal("revenue");
                    if (rev == null || rev.compareTo(BigDecimal.ZERO) < 0) {
                        rev = BigDecimal.ZERO;
                    }
                    result.add(new StatRow(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("tel"),
                            rs.getInt("stays"),
                            0,
                            rev));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute client statistics", e);
        }
        return result;
    }

    /**
     * @param granularity "month", "quarter", or "year"
     */
    public ArrayList<StatRow> getIncomeByPeriod(LocalDateTime startDate, LocalDateTime endDate, String granularity) {
        ArrayList<StatRow> result = new ArrayList<StatRow>();
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        String periodExpr;
        if ("quarter".equalsIgnoreCase(granularity)) {
            periodExpr = "CONCAT(YEAR(br.checkin), '-Q', QUARTER(br.checkin))";
        } else if ("year".equalsIgnoreCase(granularity)) {
            periodExpr = "CAST(YEAR(br.checkin) AS CHAR)";
        } else {
            periodExpr = "DATE_FORMAT(br.checkin, '%Y-%m')";
        }

        String sql = "SELECT " + periodExpr + " AS period_label, "
                + "COUNT(DISTINCT br.idbooking) AS bookings_count, "
                + "COALESCE(SUM(DATEDIFF(LEAST(br.checkout, ?), GREATEST(br.checkin, ?))), 0) AS total_days, "
                + "COALESCE(SUM("
                + "    DATEDIFF(LEAST(br.checkout, ?), GREATEST(br.checkin, ?)) * br.price "
                + "    - COALESCE(br.saleoff, 0) "
                + "    - COALESCE(bk.saleoff, 0) "
                + "    + COALESCE(us.total, 0)"
                + "), 0) AS revenue "
                + "FROM tblBookedRoom br "
                + "JOIN tblBooking bk ON bk.id = br.idbooking "
                + "LEFT JOIN (SELECT idbookedroom, SUM(price * quantity - COALESCE(saleoff, 0)) AS total "
                + "           FROM tblUsedService GROUP BY idbookedroom) us ON us.idbookedroom = br.id "
                + "WHERE br.ischeckin = 1 AND br.checkout > ? AND br.checkin < ? "
                + "GROUP BY period_label "
                + "ORDER BY period_label ASC";

        Timestamp startTs = Timestamp.valueOf(startDate);
        Timestamp endTs = Timestamp.valueOf(endDate);
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, endTs);
            ps.setTimestamp(2, startTs);
            ps.setTimestamp(3, endTs);
            ps.setTimestamp(4, startTs);
            ps.setTimestamp(5, startTs);
            ps.setTimestamp(6, endTs);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    result.add(new StatRow(
                            idx++,
                            rs.getString("period_label"),
                            rs.getInt("bookings_count") + " bookings",
                            rs.getInt("total_days"),
                            0,
                            rs.getBigDecimal("revenue")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute income statistics by " + granularity, e);
        }
        return result;
    }

    public ArrayList<StatRow> getHotelStat(LocalDateTime startDate, LocalDateTime endDate, boolean sortByFillRate) {
        ArrayList<StatRow> result = new ArrayList<StatRow>();
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            return result;
        }
        long periodDays = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
        String sql = "SELECT h.id, h.name, h.star, "
                + "COUNT(DISTINCT r.id) AS room_count, "
                + "COALESCE(SUM(DATEDIFF(LEAST(br.checkout, ?), GREATEST(br.checkin, ?))), 0) AS total_days, "
                + "COALESCE(SUM("
                + "    DATEDIFF(LEAST(br.checkout, ?), GREATEST(br.checkin, ?)) * br.price "
                + "    - COALESCE(br.saleoff, 0) "
                + "    - COALESCE(bk.saleoff, 0) "
                + "    + COALESCE(us.total, 0)"
                + "), 0) AS revenue "
                + "FROM tblHotel h "
                + "LEFT JOIN tblRoom r ON r.idhotel = h.id "
                + "LEFT JOIN tblBookedRoom br ON br.idroom = r.id AND br.ischeckin = 1 "
                + "    AND br.checkout > ? AND br.checkin < ? "
                + "LEFT JOIN tblBooking bk ON bk.id = br.idbooking "
                + "LEFT JOIN (SELECT idbookedroom, SUM(price * quantity - COALESCE(saleoff, 0)) AS total "
                + "           FROM tblUsedService GROUP BY idbookedroom) us ON us.idbookedroom = br.id "
                + "GROUP BY h.id, h.name, h.star "
                + "ORDER BY revenue DESC, h.id ASC";

        Timestamp startTs = Timestamp.valueOf(startDate);
        Timestamp endTs = Timestamp.valueOf(endDate);
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, endTs);
            ps.setTimestamp(2, startTs);
            ps.setTimestamp(3, endTs);
            ps.setTimestamp(4, startTs);
            ps.setTimestamp(5, startTs);
            ps.setTimestamp(6, endTs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int roomCount = rs.getInt("room_count");
                    int totalDays = rs.getInt("total_days");
                    double fillRate = (periodDays > 0 && roomCount > 0)
                            ? (totalDays * 100.0) / (periodDays * roomCount)
                            : 0.0;
                    result.add(new StatRow(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("star") + "\u2605 (" + roomCount + " rooms)",
                            totalDays,
                            fillRate,
                            rs.getBigDecimal("revenue")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute hotel statistics", e);
        }
        if (sortByFillRate) {
            result.sort((a, b) -> Double.compare(b.getRateMetric(), a.getRateMetric()));
        }
        return result;
    }
}
