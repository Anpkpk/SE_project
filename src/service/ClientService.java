package service;

import java.util.ArrayList;
import dao.ClientDAO;
import model.Client;

public class ClientService {
    private final ClientDAO clientDAO = new ClientDAO();

    public ArrayList<Client> searchClient(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("Please enter a client name keyword!");
        }
        return clientDAO.searchClient(key.trim());
    }

    public void addClient(Client client) {
        if (isBlank(client.getName()) || isBlank(client.getIdCard())) {
            throw new BusinessException("Full name and ID Card are required!");
        }
        if (!clientDAO.addClient(client)) {
            throw new BusinessException("Failed to add client!");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
