package com.rentmate.temp;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * =============================================================================
 * HEALTH CHECK CONTROLLER - TESTS ALL CONNECTIONS
 * =============================================================================
 * 
 * This controller tests connectivity between all three layers:
 * Frontend → Backend → Database
 * 
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │                    HEALTH CHECK FLOW DIAGRAM                            │
 * ├─────────────────────────────────────────────────────────────────────────┤
 * │                                                                         │
 * │   FRONTEND                    BACKEND                     DATABASE      │
 * │   localhost:3000              localhost:8080              localhost:3306│
 * │                                                                         │
 * │   ┌───────────┐               ┌───────────────┐          ┌───────────┐ │
 * │   │ api.ts    │    HTTP       │ HealthCtrl    │   JDBC   │  MySQL    │ │
 * │   │           │ ──────────►   │               │ ───────► │           │ │
 * │   │ api.health│    GET        │ fullHealth()  │   SQL    │ rentmate  │ │
 * │   │ .full()   │               │               │          │   _db     │ │
 * │   └───────────┘               └───────────────┘          └───────────┘ │
 * │        │                             │                         │        │
 * │        │                             │                         │        │
 * │        │  1. GET /api/health/full    │                         │        │
 * │        └─────────────────────────────►                         │        │
 * │                                      │                         │        │
 * │                              2. dataSource.getConnection()     │        │
 * │                                      └─────────────────────────►        │
 * │                                      ◄─────────────────────────┘        │
 * │                              3. Connection successful!         │        │
 * │                                                                │        │
 * │        ◄─────────────────────────────┘                         │        │
 * │        │  4. { status: "OK", database: { status: "CONNECTED" } }        │
 * │        ▼                                                       │        │
 * │   LoginPage shows                                              │        │
 * │   "Server connected"                                           │        │
 * │                                                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 * 
 * ENDPOINTS:
 * - GET /api/health      - Tests backend only
 * - GET /api/health/full - Tests backend AND database connection
 * 
 * USAGE:
 * - Frontend: api.health.full() in client/src/lib/api.ts
 * - Terminal: curl http://localhost:8080/api/health/full
 * - Browser:  http://localhost:8080/api/health/full
 * 
 * @author RentMate Team
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    // DataSource is auto-configured by Spring Boot from application.properties
    // It represents the connection pool to MySQL database
    // See: src/main/resources/application.properties (spring.datasource.* settings)
    @Autowired
    private DataSource dataSource;

    /**
     * Basic health check endpoint.
     * 
     * Use this to verify the backend is running and accepting requests.
     * 
     * Example curl command:
     *   curl http://localhost:8080/api/health
     * 
     * Example frontend fetch:
     *   fetch('http://localhost:8080/api/health')
     *     .then(res => res.json())
     *     .then(data => console.log(data.status));
     * 
     * @return JSON with status "OK" and timestamp
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        
        health.put("status", "OK");
        health.put("service", "RentMate API");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("port", 8080);
        
        return ResponseEntity.ok(health);
    }

    /**
     * Detailed health check including database connectivity.
     * 
     * This endpoint tests the actual database connection to ensure
     * the full stack (frontend -> backend -> database) is working.
     * 
     * Response includes:
     * - Backend status
     * - Database connection status
     * - Database product name and version (if connected)
     * - Error message (if connection fails)
     * 
     * Example curl command:
     *   curl http://localhost:8080/api/health/full
     * 
     * @return JSON with detailed health information
     */
    @GetMapping("/full")
    public ResponseEntity<Map<String, Object>> fullHealthCheck() {
        Map<String, Object> health = new HashMap<>();
        
        // Basic backend info
        health.put("status", "OK");
        health.put("service", "RentMate API");
        health.put("timestamp", LocalDateTime.now().toString());
        
        // Database connectivity check
        Map<String, Object> database = new HashMap<>();
        try (var connection = dataSource.getConnection()) {
            // Attempt to get a connection from the pool (auto-closed)
            var metaData = connection.getMetaData();
            
            database.put("status", "CONNECTED");
            database.put("database", metaData.getDatabaseProductName());
            database.put("version", metaData.getDatabaseProductVersion());
            database.put("url", metaData.getURL());
            
        } catch (Exception e) {
            // Database connection failed
            database.put("status", "DISCONNECTED");
            database.put("error", e.getMessage());
        }
        
        health.put("database", database);
        
        // Connection info for debugging
        Map<String, Object> connections = new HashMap<>();
        connections.put("frontend", "http://localhost:3000");
        connections.put("backend", "http://localhost:8080");
        connections.put("database", "jdbc:mysql://localhost:3306/rentmate_db");
        health.put("endpoints", connections);
        
        return ResponseEntity.ok(health);
    }
}
