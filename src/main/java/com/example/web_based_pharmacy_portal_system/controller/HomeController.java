package com.example.web_based_pharmacy_portal_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String redirectToDeliveries() {
        return "redirect:/deliveries";
    }
}
