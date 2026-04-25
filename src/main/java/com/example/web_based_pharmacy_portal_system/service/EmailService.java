package com.example.web_based_pharmacy_portal_system.service;

import com.example.web_based_pharmacy_portal_system.model.Delivery;
import com.example.web_based_pharmacy_portal_system.model.DeliveryStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendNewDeliveryEmail(Delivery delivery) {
        String subject = "Delivery Confirmation - " + delivery.getOrderName();
        String message = String.format(
                "Dear %s,\n\n" +
                        "Thank you for your order! Your delivery has been successfully created.\n\n" +
                        "Delivery Details:\n" +
                        "📦 Order Name: %s\n" +
                        "🆔 Delivery ID: %d\n" +
                        "👤 Customer: %s\n" +
                        "📞 Phone: %s\n" +
                        "📍 Address: %s\n" +
                        "📦 Quantity: %d\n" +
                        "📅 Delivery Date: %s\n" +
                        "📊 Current Status: %s\n\n" +
                        "We will keep you updated on your delivery progress. You can track your delivery status anytime.\n\n" +
                        "Thank you for choosing our pharmacy!\n\n" +
                        "Best regards,\nPharmacy Team",
                delivery.getCustomerName(),
                delivery.getOrderName(),
                delivery.getDeliveryId(),
                delivery.getCustomerName(),
                delivery.getPhoneNumber(),
                delivery.getAddress(),
                delivery.getQuantity(),
                delivery.getDeliveryDate(),
                delivery.getDeliveryStatus()
        );

        sendEmail(delivery.getEmail(), subject, message);
    }

    public void sendStatusUpdateEmail(Delivery delivery, DeliveryStatus oldStatus, DeliveryStatus newStatus) {
        String subject = "Delivery Status Update - " + delivery.getOrderName();
        String message = String.format(
                "Dear %s,\n\n" +
                        "Your delivery status has been updated:\n\n" +
                        "📦 Order: %s\n" +
                        "🆔 Delivery ID: %d\n" +
                        "🔄 Status Changed: %s → %s\n\n" +
                        "Next Steps:\n%s\n\n" +
                        "Expected Delivery Date: %s\n" +
                        "Delivery Address: %s\n\n" +
                        "We appreciate your patience. If you have any questions, please contact us.\n\n" +
                        "Best regards,\nPharmacy Team",
                delivery.getCustomerName(),
                delivery.getOrderName(),
                delivery.getDeliveryId(),
                oldStatus,
                newStatus,
                getStatusMessage(newStatus),
                delivery.getDeliveryDate(),
                delivery.getAddress()
        );

        sendEmail(delivery.getEmail(), subject, message);
    }

    public void sendDeliveryCancellationEmail(Delivery delivery) {
        String subject = "Delivery Cancelled - " + delivery.getOrderName();
        String message = String.format(
                "Dear %s,\n\n" +
                        "Your delivery has been cancelled as requested.\n\n" +
                        "Cancelled Delivery Details:\n" +
                        "📦 Order Name: %s\n" +
                        "🆔 Delivery ID: %d\n" +
                        "📅 Scheduled Date: %s\n\n" +
                        "If this cancellation was unexpected or you have any questions, please contact our customer service immediately.\n\n" +
                        "We hope to serve you again in the future.\n\n" +
                        "Best regards,\nPharmacy Team",
                delivery.getCustomerName(),
                delivery.getOrderName(),
                delivery.getDeliveryId(),
                delivery.getDeliveryDate()
        );

        sendEmail(delivery.getEmail(), subject, message);
    }

    private String getStatusMessage(DeliveryStatus status) {
        switch (status) {
            case PENDING:
                return "• Your order is being processed\n• We'll confirm shortly";
            case IN_TRANSIT:
                return "• Package is on the way\n• Track your delivery";
            case OUT_FOR_DELIVERY:
                return "• Delivery agent is nearby\n• Please be available";
            case DELIVERED:
                return "• Package delivered successfully\n• Thank you!";
            case CANCELLED:
                return "• Order has been cancelled\n• Contact support if needed";
            default:
                return "• We're processing your order";
        }
    }

    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("mohamedfaazil2003@gmail.com");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            System.out.println("Email sent successfully to " + to);
        } catch (Exception e) {
            System.err.println("Error sending email: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }
}