// handle db operation with crud
package com.example.web_based_pharmacy_portal_system.repository;

import com.example.web_based_pharmacy_portal_system.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
}