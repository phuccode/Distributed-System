package com.distributed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OrderProcessingSystemApplication: Entry point for the distributed order processing system.
 * 
 * Configuration:
 * - Java 17, Spring Boot 3.x
 * - Mock in-memory data store with ConcurrentHashMap
 * - AP-focused: Availability & Partition Tolerance
 */
@SpringBootApplication
public class OrderProcessingSystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderProcessingSystemApplication.class, args);
    }
}
