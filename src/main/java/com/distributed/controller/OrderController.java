package com.distributed.controller;

import com.distributed.model.Order;
import com.distributed.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * OrderController: REST API endpoints for order management.
 * 
 * AP Strategy: All endpoints return immediately without blocking.
 * POST creates orders in PENDING status (fast write).
 * GET operations read from in-memory store (fast reads).
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * POST /api/orders: Create new order.
     * Returns immediately with PENDING status (Availability priority).
     * 
     * AP Strategy: Non-blocking endpoint prioritizes quick response.
     * Actual order processing happens asynchronously.
     * 
     * @param createOrderRequest DTO with customerId and totalAmount
     * @return 201 CREATED with order details
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest createOrderRequest) {
        // Non-blocking order creation: returns in PENDING state
        Order order = orderService.createOrder(
            createOrderRequest.getCustomerId(),
            createOrderRequest.getTotalAmount()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
    
    /**
     * GET /api/orders/{id}: Retrieve order by ID.
     * Fast read from in-memory store (Availability).
     * May return stale data during network partitions (accepted trade-off in AP).
     * 
     * @param id Order ID
     * @return 200 OK with order, or 404 NOT_FOUND
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        return orderService.getOrder(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /api/orders: List all orders.
     * Returns snapshot of current orders (eventual consistency).
     * May not reflect very recent writes across distributed replicas.
     * 
     * @return 200 OK with list of orders
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * PATCH /api/orders/{id}/status: Update order status.
     * Simulates async processing: PENDING → PROCESSING → COMPLETED.
     * 
     * @param id Order ID
     * @param statusUpdate Status update request
     * @return 200 OK with updated order, or 404 NOT_FOUND
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable String id,
            @RequestBody UpdateStatusRequest statusUpdate) {
        return orderService.updateOrderStatus(id, statusUpdate.getStatus())
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    // DTO Classes
    
    /**
     * Request payload for creating an order.
     */
    @lombok.Data
    public static class CreateOrderRequest {
        private String customerId;
        private Double totalAmount;
    }
    
    /**
     * Request payload for updating order status.
     */
    @lombok.Data
    public static class UpdateStatusRequest {
        private Order.OrderStatus status;
    }
}
