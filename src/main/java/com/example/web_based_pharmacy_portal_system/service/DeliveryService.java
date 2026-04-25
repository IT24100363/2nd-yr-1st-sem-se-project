//handle business logic
package com.example.web_based_pharmacy_portal_system.service;

import com.example.web_based_pharmacy_portal_system.model.Delivery;
import com.example.web_based_pharmacy_portal_system.model.DeliveryHistory;
import com.example.web_based_pharmacy_portal_system.model.DeliveryStatus;
import com.example.web_based_pharmacy_portal_system.repository.DeliveryHistoryRepository;
import com.example.web_based_pharmacy_portal_system.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private DeliveryHistoryRepository deliveryHistoryRepository;

    @Autowired
    private EmailService emailService;

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public Optional<Delivery> getDeliveryById(Long id) {
        return deliveryRepository.findById(id);
    }

    public Delivery saveDelivery(Delivery delivery) {
        Delivery savedDelivery = deliveryRepository.save(delivery);

        // Create delivery history entry
        DeliveryHistory history = new DeliveryHistory(savedDelivery, savedDelivery.getDeliveryStatus(),
                "Delivery created successfully");
        deliveryHistoryRepository.save(history);

        return savedDelivery;
    }

    public Delivery updateDelivery(Long id, Delivery deliveryDetails) {
        Optional<Delivery> optionalDelivery = deliveryRepository.findById(id);
        if (optionalDelivery.isPresent()) {
            Delivery existingDelivery = optionalDelivery.get();
            DeliveryStatus oldStatus = existingDelivery.getDeliveryStatus();

            // Update fields
            existingDelivery.setOrderName(deliveryDetails.getOrderName());
            existingDelivery.setCustomerName(deliveryDetails.getCustomerName());
            existingDelivery.setAddress(deliveryDetails.getAddress());
            existingDelivery.setPhoneNumber(deliveryDetails.getPhoneNumber());
            existingDelivery.setEmail(deliveryDetails.getEmail());
            existingDelivery.setQuantity(deliveryDetails.getQuantity());
            existingDelivery.setDeliveryDate(deliveryDetails.getDeliveryDate());
            existingDelivery.setDeliveryStatus(deliveryDetails.getDeliveryStatus());

            Delivery updatedDelivery = deliveryRepository.save(existingDelivery);

            // Create history entry if status changed
            if (oldStatus != updatedDelivery.getDeliveryStatus()) {
                DeliveryHistory history = new DeliveryHistory(updatedDelivery, updatedDelivery.getDeliveryStatus(),
                        "Status updated from " + oldStatus + " to " + updatedDelivery.getDeliveryStatus());
                deliveryHistoryRepository.save(history);

                // Send email notification
                emailService.sendStatusUpdateEmail(updatedDelivery, oldStatus, updatedDelivery.getDeliveryStatus());
            }

            return updatedDelivery;
        }
        return null;
    }

    public void deleteDelivery(Long id) {
        deliveryRepository.deleteById(id);
    }

    public List<DeliveryHistory> getDeliveryHistory(Long deliveryId) {
        Optional<Delivery> delivery = deliveryRepository.findById(deliveryId);
        return delivery.map(deliveryHistoryRepository::findByDeliveryOrderByUpdateDateDesc)
                .orElse(List.of());
    }
}