package com.example.web_based_pharmacy_portal_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_history")
public class DeliveryHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long historyId;

    @ManyToOne
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    private LocalDateTime updateDate;
    private String notes;

    // Constructors
    public DeliveryHistory() {
        this.updateDate = LocalDateTime.now();
    }

    public DeliveryHistory(Delivery delivery, DeliveryStatus status, String notes) {
        this();
        this.delivery = delivery;
        this.status = status;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }

    public Delivery getDelivery() { return delivery; }
    public void setDelivery(Delivery delivery) { this.delivery = delivery; }

    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }

    public LocalDateTime getUpdateDate() { return updateDate; }
    public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}