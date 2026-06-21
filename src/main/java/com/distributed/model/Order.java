package com.distributed.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Order entity representing a customer order in the distributed system.
 * Uses simple POJO with Lombok annotations to reduce boilerplate.
 * 
 * AP Strategy: Status is set immediately to PENDING on creation (fast write),
 * actual processing status updates occur asynchronously, supporting eventual consistency.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    private String id;
    private String customerId;
    private Double totalAmount;
    
    /**
     * Status enum: PENDING (immediate), PROCESSING (eventual), COMPLETED
     * This reflects AP: immediate availability (PENDING) over consistency
     */
    private OrderStatus status;
    
    private LocalDateTime createdAt;
    
    public enum OrderStatus {
        PENDING,      // Immediate state after creation (AP: High Availability)
        PROCESSING,   // Eventual state after async processing
        COMPLETED,    // Final state
        FAILED        // Error state
    }
}
