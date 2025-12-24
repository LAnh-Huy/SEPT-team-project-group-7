package com.rentmate.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Simple test controller with a welcome message.
// This was likely created during initial development to test if the backend is working.
// The single endpoint returns a greeting message.
@RestController
public class RentController {

    // Returns a welcome message - useful for quick backend testing
    @GetMapping("/api/greeting")
    public String sayGreeting() {
        return "Welcome to RentMate!";
    }
}
