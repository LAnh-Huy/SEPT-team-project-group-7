package com.rentmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// This is the main entry point for the entire RentMate backend application.
// When you run this, Spring Boot starts up the web server and loads all the components.
//
// What happens when this runs:
// 1. Spring Boot scans all files in the com.rentmate package
// 2. It finds all @RestController, @Service, @Repository, @Configuration classes
// 3. It sets up the database connection using application.properties
// 4. It starts the embedded Tomcat web server on port 8080
// 5. All API endpoints become available (like /api/auth/login, /api/properties, etc.)
// 6. The app is now ready to receive requests from the frontend
//
// The @SpringBootApplication annotation is like three annotations in one:
// - @Configuration: marks this as a configuration class
// - @EnableAutoConfiguration: automatically configures Spring based on dependencies
// - @ComponentScan: tells Spring to scan this package for components
//
// To run: either use "mvn spring-boot:run" in terminal or run this main method in your IDE.
@SpringBootApplication
@EnableScheduling
public class RentMateApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentMateApplication.class, args);
    }

}
