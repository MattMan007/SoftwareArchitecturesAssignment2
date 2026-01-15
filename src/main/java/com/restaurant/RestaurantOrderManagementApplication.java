package com.restaurant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Main Application Class for Restaurant Order Management System
 * 
 * This application demonstrates the implementation of four behavioral design patterns:
 * 1. Chain of Responsibility - Order validation pipeline
 * 2. Command - Order operations (place, cancel, modify)
 * 3. Observer - Notification system for order status changes
 * 4. Strategy - Multiple payment methods
 * 
 * @author Software Architecture Course
 * @version 1.0
 */
@Slf4j
@SpringBootApplication
@EnableAspectJAutoProxy
public class RestaurantOrderManagementApplication {

    public static void main(String[] args) {
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║   Restaurant Order Management System Starting...          ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        SpringApplication.run(RestaurantOrderManagementApplication.class, args);
        
        log.info("");
        log.info("✅ Application started successfully!");
        log.info("📄 Swagger UI: http://localhost:8080/swagger-ui.html");
        log.info("🗄️  H2 Console: http://localhost:8080/h2-console");
        log.info("   JDBC URL: jdbc:h2:mem:restaurantdb");
        log.info("   Username: admin");
        log.info("   Password: admin123");
        log.info("");
    }
}

