package com.rentmate.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// This controller provides health check endpoints to verify the system is running properly.
// Think of it as the system's pulse check - testing if all the pieces are connected and working.
//
// How health checks work:
// 1. Frontend or monitoring tool sends a GET request to /api/health or /api/health/full
// 2. Backend responds with status information
// 3. For basic check (/api/health): just confirms the backend is running
// 4. For full check (/api/health/full): also tests database connection
//
// This is useful for:
// - Debugging connection issues between frontend and backend
// - Making sure the database is accessible
// - Monitoring the system health in production
// - Quick smoke tests after deployment
//
// Related files:
// - application.properties (database connection settings)
// - Frontend health check calls in client/src/lib/api.ts
@RestController
@RequestMapping("/api/health")
public class HealthController {

    // Database connection pool - Spring Boot sets this up automatically from application.properties
    @Autowired
    private DataSource dataSource;

    // Basic health check - just confirms the backend is alive and responding.
    // This endpoint doesn't test the database, it only proves the Spring Boot server is running.
    // Returns: { "status": "OK", "service": "RentMate API", "timestamp": "...", "port": 8080 }
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();

        health.put("status", "OK");
        health.put("service", "RentMate API");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("port", 8080);

        return ResponseEntity.ok(health);
    }

    // Comprehensive health check - tests both backend and database connectivity.
    // This actually opens a connection to the database to make sure everything is working.
    // Returns detailed information including database name, version, and connection status.
    // Use this to diagnose connection problems or verify the full stack is operational.
    @GetMapping("/full")
    public ResponseEntity<Map<String, Object>> fullHealthCheck() {
        Map<String, Object> health = new HashMap<>();

        // Basic backend information
        health.put("status", "OK");
        health.put("service", "RentMate API");
        health.put("timestamp", LocalDateTime.now().toString());

        // Now test the database connection
        Map<String, Object> database = new HashMap<>();
        try (var connection = dataSource.getConnection()) {
            // Try to get a database connection (it will auto-close when done)
            var metaData = connection.getMetaData();

            // Connection successful! Gather database details
            database.put("status", "CONNECTED");
            database.put("database", metaData.getDatabaseProductName());
            database.put("version", metaData.getDatabaseProductVersion());
            database.put("url", metaData.getURL());

        } catch (Exception e) {
            // Connection failed - include error details for debugging
            database.put("status", "DISCONNECTED");
            database.put("error", e.getMessage());
        }

        health.put("database", database);

        // Add helpful connection URLs for reference
        Map<String, Object> connections = new HashMap<>();
        connections.put("frontend", "http://localhost:3000");
        connections.put("backend", "http://localhost:8080");
        connections.put("database", "jdbc:mysql://localhost:3306/rentmate_db");
        health.put("endpoints", connections);

        return ResponseEntity.ok(health);
    }
}
