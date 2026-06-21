package com.distributed.controller;

import com.distributed.model.Order;
import com.distributed.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for OrderController.
 * Tests AP strategy: immediate response with eventual consistency.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class OrderControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private OrderService orderService;
    
    @BeforeEach
    public void setup() {
        // Clear orders before each test
    }
    
    @Test
    public void testCreateOrderReturnsImmediatePendingStatus() throws Exception {
        String requestBody = "{\"customerId\":\"CUST001\",\"totalAmount\":99.99}";
        
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId", equalTo("CUST001")))
                .andExpect(jsonPath("$.totalAmount", equalTo(99.99)))
                .andExpect(jsonPath("$.status", equalTo("PENDING")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }
    
    @Test
    public void testGetOrderReturnsOrderDetails() throws Exception {
        // Create order
        Order order = orderService.createOrder("CUST002", 150.00);
        
        // Retrieve order
        mockMvc.perform(get("/api/orders/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(order.getId())))
                .andExpect(jsonPath("$.customerId", equalTo("CUST002")))
                .andExpect(jsonPath("$.status", equalTo("PENDING")));
    }
    
    @Test
    public void testGetOrderNotFound() throws Exception {
        mockMvc.perform(get("/api/orders/nonexistent-id"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    public void testListAllOrders() throws Exception {
        // Create multiple orders
        orderService.createOrder("CUST001", 100.0);
        orderService.createOrder("CUST002", 200.0);
        
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }
    
    @Test
    public void testUpdateOrderStatus() throws Exception {
        Order order = orderService.createOrder("CUST003", 250.0);
        String statusUpdateBody = "{\"status\":\"PROCESSING\"}";
        
        mockMvc.perform(patch("/api/orders/" + order.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(statusUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("PROCESSING")));
    }
}
