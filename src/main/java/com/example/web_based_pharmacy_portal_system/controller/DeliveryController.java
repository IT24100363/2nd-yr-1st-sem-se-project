//frontend backend communication
package com.example.web_based_pharmacy_portal_system.controller;


import com.example.web_based_pharmacy_portal_system.model.Delivery;
import com.example.web_based_pharmacy_portal_system.model.DeliveryStatus;
import com.example.web_based_pharmacy_portal_system.service.DeliveryService;
import com.example.web_based_pharmacy_portal_system.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/deliveries")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private EmailService emailService;

    @GetMapping
    public String getAllDeliveries(Model model) {
        model.addAttribute("deliveries", deliveryService.getAllDeliveries());
        return "index";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("delivery", new Delivery());
        return "add";
    }

    @PostMapping("/add")
    public String addDelivery(@ModelAttribute Delivery delivery, RedirectAttributes redirectAttributes) {
        try {
            Delivery savedDelivery = deliveryService.saveDelivery(delivery);

            // Send new delivery confirmation email
            emailService.sendNewDeliveryEmail(savedDelivery);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Delivery created successfully and confirmation email sent to " + delivery.getEmail());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Delivery created but failed to send email notification: " + e.getMessage());
        }
        return "redirect:/deliveries";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
        if (delivery.isPresent()) {
            model.addAttribute("delivery", delivery.get());
            // Store old status for comparison during update
            model.addAttribute("oldStatus", delivery.get().getDeliveryStatus());
            return "update";
        }
        return "redirect:/deliveries";
    }

    @PostMapping("/update/{id}")
    public String updateDelivery(@PathVariable Long id, @ModelAttribute Delivery delivery,
                                 @RequestParam("oldStatus") DeliveryStatus oldStatus,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Get the delivery before update to compare status
            Optional<Delivery> existingDeliveryOpt = deliveryService.getDeliveryById(id);
            if (existingDeliveryOpt.isPresent()) {
                Delivery existingDelivery = existingDeliveryOpt.get();
                DeliveryStatus newStatus = delivery.getDeliveryStatus();

                // Update the delivery
                Delivery updatedDelivery = deliveryService.updateDelivery(id, delivery);

                // Check if status changed and send email
                if (!existingDelivery.getDeliveryStatus().equals(newStatus)) {
                    emailService.sendStatusUpdateEmail(updatedDelivery, existingDelivery.getDeliveryStatus(), newStatus);
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Delivery updated successfully and status update email sent to " + delivery.getEmail());
                } else {
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Delivery updated successfully");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Delivery updated but failed to send email notification: " + e.getMessage());
        }
        return "redirect:/deliveries";
    }

    @GetMapping("/view/{id}")
    public String viewDelivery(@PathVariable Long id, Model model) {
        Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
        if (delivery.isPresent()) {
            model.addAttribute("delivery", delivery.get());
            model.addAttribute("history", deliveryService.getDeliveryHistory(id));
            return "read";
        }
        return "redirect:/deliveries";
    }

    @GetMapping("/timeline/{id}")
    public String showTimeline(@PathVariable Long id, Model model) {
        Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
        if (delivery.isPresent()) {
            model.addAttribute("delivery", delivery.get());
            model.addAttribute("history", deliveryService.getDeliveryHistory(id));
            return "timeline";
        }
        return "redirect:/deliveries";
    }

    @GetMapping("/delete/{id}")
    public String deleteDelivery(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
            if (delivery.isPresent()) {
                // Send cancellation email before deleting
                emailService.sendDeliveryCancellationEmail(delivery.get());

                deliveryService.deleteDelivery(id);

                redirectAttributes.addFlashAttribute("successMessage",
                        "Delivery deleted successfully and cancellation email sent to " + delivery.get().getEmail());
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error deleting delivery: " + e.getMessage());
        }
        return "redirect:/deliveries";
    }

    // Additional endpoint for manual status update with email notification
    @PostMapping("/update-status/{id}")
    public String updateDeliveryStatus(@PathVariable Long id,
                                       @RequestParam DeliveryStatus newStatus,
                                       RedirectAttributes redirectAttributes) {
        try {
            Optional<Delivery> deliveryOpt = deliveryService.getDeliveryById(id);
            if (deliveryOpt.isPresent()) {
                Delivery delivery = deliveryOpt.get();
                DeliveryStatus oldStatus = delivery.getDeliveryStatus();

                // Update only the status
                delivery.setDeliveryStatus(newStatus);
                Delivery updatedDelivery = deliveryService.updateDelivery(id, delivery);

                // Send status update email
                if (!oldStatus.equals(newStatus)) {
                    emailService.sendStatusUpdateEmail(updatedDelivery, oldStatus, newStatus);
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Status updated successfully and notification email sent to " + delivery.getEmail());
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update status: " + e.getMessage());
        }
        return "redirect:/deliveries/view/" + id;
    }
}