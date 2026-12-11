package service;

import java.util.ArrayList;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.ClientDAO;
import model.Client;

public class ClientService {
    private static final Logger LOG = LoggerFactory.getLogger(ClientService.class);
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[A-Za-z0-9]{6,20}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{9,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final ClientDAO clientDAO = new ClientDAO();

    public ArrayList<Client> searchClient(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("Please enter a client name keyword!");
        }
        return clientDAO.searchClient(key.trim());
    }

    public void addClient(Client client) {
        if (client == null || isBlank(client.getName()) || isBlank(client.getIdCard())) {
            throw new BusinessException("Full name and ID Card (CCCD) are required!");
        }
        String idCard = client.getIdCard().trim();
        if (!ID_CARD_PATTERN.matcher(idCard).matches()) {
            throw new BusinessException("Invalid ID Card / CCCD! Use 6-20 alphanumeric characters (e.g. 001200012345).");
        }
        if (!isBlank(client.getTel())) {
            String tel = client.getTel().trim().replaceAll("[\\s-]", "");
            if (!PHONE_PATTERN.matcher(tel).matches()) {
                throw new BusinessException("Invalid phone number! Enter 9-15 digits (optional leading +).");
            }
            client.setTel(tel);
        }
        if (!isBlank(client.getEmail())) {
            String email = client.getEmail().trim();
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                throw new BusinessException("Invalid email format! Example: name@example.com");
            }
            client.setEmail(email);
        }
        client.setIdCard(idCard);
        if (!clientDAO.addClient(client)) {
            throw new BusinessException("Failed to add client!");
        }
        LOG.info("Client id={} added: {}", client.getId(), client.getName());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
