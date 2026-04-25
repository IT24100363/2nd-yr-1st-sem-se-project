// handle db operation with crud
package com.example.web_based_pharmacy_portal_system.repository;

import com.example.web_based_pharmacy_portal_system.model.Delivery;
import com.example.web_based_pharmacy_portal_system.model.DeliveryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryHistoryRepository extends JpaRepository<DeliveryHistory, Long> {
    List<DeliveryHistory> findByDeliveryOrderByUpdateDateDesc(Delivery delivery);
}