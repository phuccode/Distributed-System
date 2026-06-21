package com.distributed.repository;

import com.distributed.model.Order;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OrderRepository: Mock repository simulating a distributed, eventually-consistent NoSQL store.
 * 
 * AP Strategy Implementation:
 * - Uses ConcurrentHashMap for thread-safe, non-blocking writes (Availability)
 * - No locking or transaction management; writes return immediately
 * - Simulates distributed systems where eventual consistency is acceptable
 * - Fast writes with temporary inconsistency between replicas (not enforced here, but conceptual)
 */
@Repository
public class OrderRepository {
    
    // Mock data store: simulates distributed NoSQL DB with thread-safe writes
    private final ConcurrentHashMap<String, Order> orderStore = new ConcurrentHashMap<>();
    
    /**
     * Save order: Non-blocking, immediate write (AP: Availability Priority)
     */
    public Order save(Order order) {
        // Atomic operation: no transaction boundary, returns immediately
        orderStore.put(order.getId(), order);
        return order;
    }
    
    /**
     * Find order by ID: Reads from in-memory store
     * In real AP systems, may return stale data during partition (accepted trade-off)
     */
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orderStore.get(id));
    }
    
    /**
     * Find all orders: Returns snapshot of current state
     * May not reflect very recent writes in distributed scenario (Eventual Consistency)
     */
    public List<Order> findAll() {
        return new ArrayList<>(orderStore.values());
    }
    
    /**
     * Update order: Non-blocking overwrite supporting concurrent updates
     */
    public Optional<Order> updateStatus(String id, Order.OrderStatus newStatus) {
        return Optional.ofNullable(orderStore.computeIfPresent(id, (key, order) -> {
            order.setStatus(newStatus);
            return order;
        }));
    }
    
    /**
     * Delete order: Removes from store
     */
    public void deleteById(String id) {
        orderStore.remove(id);
    }
    
    /**
     * Clear all orders: For testing purposes
     */
    public void deleteAll() {
        orderStore.clear();
    }
    
    /**
     * Get store size: Current number of orders
     */
    public long count() {
        return orderStore.size();
    }
}
