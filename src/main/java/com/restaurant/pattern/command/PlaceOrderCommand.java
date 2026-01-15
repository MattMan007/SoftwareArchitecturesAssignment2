package com.restaurant.pattern.command;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import com.restaurant.pattern.chainofresponsibility.OrderValidationHandler;
import com.restaurant.pattern.chainofresponsibility.ValidationResult;
import com.restaurant.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Command to place a new order
 * Validates and persists the order
 */
@Slf4j
public class PlaceOrderCommand implements OrderCommand {
    
    private final Order order;
    private final OrderRepository orderRepository;
    private final OrderValidationHandler validationChain;
    private Long savedOrderId;
    
    public PlaceOrderCommand(Order order, OrderRepository orderRepository, 
                            OrderValidationHandler validationChain) {
        this.order = order;
        this.orderRepository = orderRepository;
        this.validationChain = validationChain;
    }
    
    @Override
    public CommandResult execute() {
        log.info("Executing PlaceOrderCommand for customer: {}", order.getCustomerName());
        
        try {
            // Validate order through the chain
            ValidationResult validationResult = validationChain.validate(order);
            
            if (!validationResult.isValid()) {
                log.warn("Order validation failed: {}", validationResult.getMessage());
                return CommandResult.failure("Validation failed: " + validationResult.getMessage());
            }
            
            // Set initial status
            order.setStatus(OrderStatus.PENDING);
            
            // Save order to database
            Order savedOrder = orderRepository.save(order);
            savedOrderId = savedOrder.getId();
            
            log.info("Order placed successfully with ID: {}", savedOrderId);
            return CommandResult.success("Order placed successfully", savedOrder);
            
        } catch (Exception e) {
            log.error("Error placing order: {}", e.getMessage(), e);
            return CommandResult.failure("Error placing order: " + e.getMessage());
        }
    }
    
    @Override
    public CommandResult undo() {
        log.info("Undoing PlaceOrderCommand for order ID: {}", savedOrderId);
        
        if (savedOrderId == null) {
            return CommandResult.failure("Cannot undo: Order was not saved");
        }
        
        try {
            orderRepository.deleteById(savedOrderId);
            log.info("Order {} deleted successfully", savedOrderId);
            return CommandResult.success("Order cancelled and removed");
        } catch (Exception e) {
            log.error("Error undoing order placement: {}", e.getMessage(), e);
            return CommandResult.failure("Error undoing order: " + e.getMessage());
        }
    }
    
    @Override
    public Order getOrder() {
        return order;
    }
    
    @Override
    public String getDescription() {
        return "Place Order for " + order.getCustomerName();
    }
}

