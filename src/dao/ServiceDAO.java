package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import model.Service;
import model.UsedService;

public class ServiceDAO extends DAO {

    public ServiceDAO() {
        super();
    }

    public ArrayList<Service> getAllServices() {
        ArrayList<Service> result = new ArrayList<Service>();
        String sql = "SELECT id, name, unity, price, des FROM tblService ORDER BY id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapService(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load services", e);
        }
        return result;
    }

    public boolean addService(Service service) {
        if (service == null || service.getName() == null || service.getName().trim().isEmpty()
                || service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String sql = "INSERT INTO tblService(name, unity, price, des) VALUES(?, ?, ?, ?)";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, service.getName().trim());
            ps.setString(2, service.getUnity() != null ? service.getUnity().trim() : "");
            ps.setBigDecimal(3, service.getPrice());
            ps.setString(4, service.getDes() != null ? service.getDes().trim() : "");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    service.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add service '" + service.getName() + "'", e);
        }
    }

    public boolean updateService(Service service) {
        if (service == null || service.getId() <= 0
                || service.getName() == null || service.getName().trim().isEmpty()
                || service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String sql = "UPDATE tblService SET name = ?, unity = ?, price = ?, des = ? WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, service.getName().trim());
            ps.setString(2, service.getUnity() != null ? service.getUnity().trim() : "");
            ps.setBigDecimal(3, service.getPrice());
            ps.setString(4, service.getDes() != null ? service.getDes().trim() : "");
            ps.setInt(5, service.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update service id=" + service.getId(), e);
        }
    }

    public boolean deleteService(int id) {
        if (id <= 0) {
            return false;
        }
        String sql = "DELETE FROM tblService WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete service id=" + id, e);
        }
    }

    public ArrayList<UsedService> getUsedServicesByBookedRoom(int bookedRoomId) {
        ArrayList<UsedService> result = new ArrayList<UsedService>();
        String sql = "SELECT us.id, us.quantity, us.price, us.saleoff, "
                + "s.id AS idservice, s.name, s.unity, s.price AS serviceprice, s.des "
                + "FROM tblUsedService us "
                + "LEFT JOIN tblService s ON s.id = us.idservice "
                + "WHERE us.idbookedroom = ? ORDER BY us.id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookedRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Service s = new Service();
                    s.setId(rs.getInt("idservice"));
                    s.setName(rs.getString("name"));
                    s.setUnity(rs.getString("unity"));
                    BigDecimal sp = rs.getBigDecimal("serviceprice");
                    s.setPrice(sp != null ? sp : BigDecimal.ZERO);
                    s.setDes(rs.getString("des"));

                    UsedService us = new UsedService();
                    us.setId(rs.getInt("id"));
                    us.setService(s);
                    us.setQuantity(rs.getInt("quantity"));
                    us.setPrice(rs.getBigDecimal("price"));
                    us.setSaleoff(rs.getBigDecimal("saleoff"));
                    result.add(us);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load used services for bookedRoomId=" + bookedRoomId, e);
        }
        return result;
    }

    public boolean addUsedService(int bookedRoomId, UsedService us) {
        if (bookedRoomId <= 0 || us == null || us.getService() == null || us.getService().getId() <= 0
                || us.getQuantity() <= 0 || us.getPrice() == null
                || us.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String sql = "INSERT INTO tblUsedService(idbookedroom, idservice, quantity, price, saleoff) "
                + "VALUES(?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookedRoomId);
            ps.setInt(2, us.getService().getId());
            ps.setInt(3, us.getQuantity());
            ps.setBigDecimal(4, us.getPrice());
            ps.setBigDecimal(5, us.getSaleoff() != null ? us.getSaleoff() : BigDecimal.ZERO);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    us.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add used service for bookedRoomId=" + bookedRoomId, e);
        }
    }

    public boolean deleteUsedService(int usedServiceId) {
        if (usedServiceId <= 0) {
            return false;
        }
        String sql = "DELETE FROM tblUsedService WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usedServiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete used service id=" + usedServiceId, e);
        }
    }

    private Service mapService(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setUnity(rs.getString("unity"));
        s.setPrice(rs.getBigDecimal("price"));
        s.setDes(rs.getString("des"));
        return s;
    }
}
