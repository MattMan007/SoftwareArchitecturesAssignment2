package com.restaurant.controller;

import com.restaurant.dto.OrderDTO;
import com.restaurant.entity.OrderStatus;
import com.restaurant.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Order Management
 * Provides endpoints for order operations
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order Management", description = "APIs for managing restaurant orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @Operation(summary = "Place a new order", 
               description = "Creates a new order with validation, payment processing, and notifications")
    @PostMapping
    public ResponseEntity<OrderDTO> placeOrder(
            @Valid @RequestBody OrderDTO orderDTO) {
        log.info("REST: Placing new order for customer: {}", orderDTO.getCustomerName());
        
        try {
            OrderDTO createdOrder = orderService.placeOrder(orderDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (Exception e) {
            log.error("Error placing order: {}", e.getMessage());
            throw new RuntimeException("Failed to place order: " + e.getMessage());
        }
    }
    
    @Operation(summary = "Get all orders", 
               description = "Retrieves all orders from the system")
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        log.info("REST: Fetching all orders");
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    @Operation(summary = "Get order by ID", 
               description = "Retrieves a specific order by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        log.info("REST: Fetching order with ID: {}", id);
        
        return orderService.getOrderById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(summary = "Update order status", 
               description = "Updates the status of an existing order")
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Parameter(description = "New status") @RequestParam OrderStatus status) {
        log.info("REST: Updating order {} status to {}", id, status);
        
        try {
            OrderDTO updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            log.error("Error updating order status: {}", e.getMessage());
            throw new RuntimeException("Failed to update status: " + e.getMessage());
        }
    }
    
    @Operation(summary = "Cancel order", 
               description = "Cancels an existing order")
    @DeleteMapping("/{id}")
    public ResponseEntity<OrderDTO> cancelOrder(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        log.info("REST: Cancelling order {}", id);
        
        try {
            OrderDTO cancelledOrder = orderService.cancelOrder(id);
            return ResponseEntity.ok(cancelledOrder);
        } catch (Exception e) {
            log.error("Error cancelling order: {}", e.getMessage());
            throw new RuntimeException("Failed to cancel order: " + e.getMessage());
        }
    }
    
    @Operation(summary = "Get orders by customer email", 
               description = "Retrieves all orders for a specific customer")
    @GetMapping("/customer/{email}")
    public ResponseEntity<List<OrderDTO>> getOrdersByCustomerEmail(
            @Parameter(description = "Customer email") @PathVariable String email) {
        log.info("REST: Fetching orders for customer: {}", email);
        List<OrderDTO> orders = orderService.getOrdersByCustomerEmail(email);
        return ResponseEntity.ok(orders);
    }
    
    @Operation(summary = "Get orders by status", 
               description = "Retrieves all orders with a specific status")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderDTO>> getOrdersByStatus(
            @Parameter(description = "Order status") @PathVariable OrderStatus status) {
        log.info("REST: Fetching orders with status: {}", status);
        List<OrderDTO> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }
    
    @Operation(summary = "Get recent orders", 
               description = "Retrieves orders from the last N hours")
    @GetMapping("/recent")
    public ResponseEntity<List<OrderDTO>> getRecentOrders(
            @Parameter(description = "Number of hours") @RequestParam(defaultValue = "24") int hours) {
        log.info("REST: Fetching orders from last {} hours", hours);
        List<OrderDTO> orders = orderService.getRecentOrders(hours);
        return ResponseEntity.ok(orders);
    }
    
    @Operation(summary = "Undo last command", 
               description = "Undoes the last executed command (Command Pattern demo)")
    @PostMapping("/undo")
    public ResponseEntity<String> undoLastCommand() {
        log.info("REST: Undoing last command");
        String result = orderService.undoLastCommand();
        return ResponseEntity.ok(result);
    }
    
    @Operation(summary = "Get command history", 
               description = "Retrieves the history of executed commands")
    @GetMapping("/history")
    public ResponseEntity<List<String>> getCommandHistory() {
        log.info("REST: Fetching command history");
        List<String> history = orderService.getCommandHistory();
        return ResponseEntity.ok(history);
    }
}

