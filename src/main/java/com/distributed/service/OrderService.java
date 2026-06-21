package com.distributed.service;

import com.distributed.model.Order;
import com.distributed.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * OrderService: Business logic layer for order processing.
 * 
 * AP Strategy: Implements fast, non-blocking order creation.
 * Returns immediately with PENDING status (Availability priority).
 * Actual processing happens asynchronously (eventual consistency).
 */
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    
    /**
     * Create new order: Non-blocking, returns immediately with PENDING status.
     * This reflects the AP strategy - prioritizes availability over consistency.
     * In a real system, async workers would process the order and update status eventually.
     * 
     * @param customerId Customer placing the order
     * @param totalAmount Order total
     * @return Order with PENDING status and generated ID
     */
    public Order createOrder(String customerId, Double totalAmount) {
        // Generate unique ID (simulates distributed ID generation like Snowflake, UUID)
        String orderId = UUID.randomUUID().toString();
        
        // Create order in PENDING state: fast write, immediate response (AP principle)
        Order order = new Order(
            orderId,
            customerId,
            totalAmount,
            Order.OrderStatus.PENDING,  // Immediate state
            LocalDateTime.now()
        );
        
        // Non-blocking save to ConcurrentHashMap (thread-safe, no locks)
        return orderRepository.save(order);
    }
    
    /**
     * Retrieve order by ID: Fast read from in-memory store.
     * May return stale data in distributed partition scenario (AP trade-off).
     * 
     * @param orderId Order ID
     * @return Order if exists
     */
    public Optional<Order> getOrder(String orderId) {
        return orderRepository.findById(orderId);
    }
    
    /**
     * List all orders: Snapshot of current state.
     * In distributed systems, might not include very recent writes (eventual consistency).
     * 
     * @return All orders
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    /**
     * Update order status: Non-blocking update (simulates async processing).
     * Called by background jobs to transition PENDING → PROCESSING → COMPLETED.
     * 
     * @param orderId Order ID
     * @param newStatus New status
     * @return Updated order
     */
    public Optional<Order> updateOrderStatus(String orderId, Order.OrderStatus newStatus) {
        return orderRepository.updateStatus(orderId, newStatus);
    }
}
