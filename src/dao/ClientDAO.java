package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import model.Client;

public class ClientDAO extends DAO {

    public ClientDAO() {
        super();
    }

    /**
     * Search all clients in tblClient whose name contains the key.
     *
     * @param key search keyword
     * @return list of matching clients
     * @throws DataAccessException on database errors
     */
    public ArrayList<Client> searchClient(String key) {
        ArrayList<Client> result = new ArrayList<Client>();
        if (key == null) {
            return result;
        }
        String sql = "SELECT * FROM tblClient WHERE name LIKE ? ESCAPE '!' ORDER BY id ASC";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + escapeLike(key) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Client client = new Client();
                    client.setId(rs.getInt("id"));
                    client.setName(rs.getString("name"));
                    client.setIdCard(rs.getString("idcard"));
                    client.setAddress(rs.getString("address"));
                    client.setTel(rs.getString("tel"));
                    client.setEmail(rs.getString("email"));
                    client.setNote(rs.getString("note"));
                    result.add(client);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search clients by key '" + key + "'", e);
        }
        return result;
    }

    /**
     * Insert a new client into tblClient and set its generated ID.
     *
     * @param client client to add
     * @return true if inserted successfully, false if input is invalid
     * @throws DataAccessException on database errors
     */
    public boolean addClient(Client client) {
        if (client == null
                || client.getName() == null || client.getName().trim().isEmpty()
                || client.getIdCard() == null || client.getIdCard().trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO tblClient(name, idcard, address, tel, email, note) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getName().trim());
            ps.setString(2, client.getIdCard().trim());
            ps.setString(3, client.getAddress() != null ? client.getAddress().trim() : "");
            ps.setString(4, client.getTel() != null ? client.getTel().trim() : "");
            ps.setString(5, client.getEmail() != null ? client.getEmail().trim() : "");
            ps.setString(6, client.getNote() != null ? client.getNote().trim() : "");
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    client.setId(generatedKeys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add client '" + client.getName() + "'", e);
        }
    }

    private static String escapeLike(String keyword) {
        return keyword.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
