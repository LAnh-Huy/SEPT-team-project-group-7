package com.rentmate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RentController {
    @GetMapping("/api/greeting")
    public String sayGreeting() {
        return "Welcome to RentMate!";
    }
}

