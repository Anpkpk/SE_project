package service;

import java.math.BigDecimal;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.ServiceDAO;
import model.Service;
import model.UsedService;

public class ServiceService {
    private static final Logger LOG = LoggerFactory.getLogger(ServiceService.class);
    private final ServiceDAO serviceDAO = new ServiceDAO();

    public ArrayList<Service> getAllServices() {
        return serviceDAO.getAllServices();
    }

    public void addService(Service service) {
        validateService(service);
        if (!serviceDAO.addService(service)) {
            throw new BusinessException("Failed to add service!");
        }
    }

    public void updateService(Service service) {
        if (service == null || service.getId() <= 0) {
            throw new BusinessException("Invalid service selected!");
        }
        validateService(service);
        if (!serviceDAO.updateService(service)) {
            throw new BusinessException("Failed to update service!");
        }
    }

    public void deleteService(int serviceId) {
        if (serviceId <= 0) {
            throw new BusinessException("Invalid service selected!");
        }
        if (!serviceDAO.deleteService(serviceId)) {
            throw new BusinessException("Cannot delete this service because it is already used in bookings.");
        }
    }

    public ArrayList<UsedService> getUsedServicesByBookedRoom(int bookedRoomId) {
        return serviceDAO.getUsedServicesByBookedRoom(bookedRoomId);
    }

    public void addUsedService(int bookedRoomId, Service service, int quantity, BigDecimal saleoff) {
        if (bookedRoomId <= 0) {
            throw new BusinessException("Please select a checked-in room first!");
        }
        if (service == null || service.getId() <= 0) {
            throw new BusinessException("Please select a service!");
        }
        if (quantity <= 0) {
            throw new BusinessException("Quantity must be at least 1!");
        }
        BigDecimal effectiveSaleoff = saleoff != null ? saleoff : BigDecimal.ZERO;
        BigDecimal lineSubtotal = service.getPrice().multiply(BigDecimal.valueOf(quantity));
        if (effectiveSaleoff.compareTo(BigDecimal.ZERO) < 0 || effectiveSaleoff.compareTo(lineSubtotal) > 0) {
            throw new BusinessException("Service sale-off must be between 0 and " + lineSubtotal.toPlainString() + "!");
        }
        UsedService us = new UsedService();
        us.setService(service);
        us.setQuantity(quantity);
        us.setPrice(service.getPrice());
        us.setSaleoff(effectiveSaleoff);
        if (!serviceDAO.addUsedService(bookedRoomId, us)) {
            throw new BusinessException("Failed to record used service!");
        }
        LOG.info("Used service saved for booked room id={}: {} x{}, sale-off={}", bookedRoomId, service.getName(),
                quantity, effectiveSaleoff);
    }

    public void deleteUsedService(int usedServiceId) {
        if (usedServiceId <= 0 || !serviceDAO.deleteUsedService(usedServiceId)) {
            throw new BusinessException("Failed to remove used service!");
        }
    }

    private void validateService(Service service) {
        if (service == null || service.getName() == null || service.getName().trim().isEmpty()) {
            throw new BusinessException("Service name is required!");
        }
        if (service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Service price must be a non-negative number!");
        }
    }
}
