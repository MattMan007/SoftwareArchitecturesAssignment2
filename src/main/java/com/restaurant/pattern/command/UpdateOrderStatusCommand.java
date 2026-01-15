package com.restaurant.pattern.command;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import com.restaurant.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Command to update order status
 * Supports undo operation
 */
@Slf4j
public class UpdateOrderStatusCommand implements OrderCommand {
    
    private final Order order;
    private final OrderStatus newStatus;
    private final OrderRepository orderRepository;
    private OrderStatus previousStatus;
    
    public UpdateOrderStatusCommand(Order order, OrderStatus newStatus, 
                                   OrderRepository orderRepository) {
        this.order = order;
        this.newStatus = newStatus;
        this.orderRepository = orderRepository;
    }
    
    @Override
    public CommandResult execute() {
        log.info("Executing UpdateOrderStatusCommand for order ID: {} to status: {}", 
            order.getId(), newStatus);
        
        try {
            // Store previous status for undo
            previousStatus = order.getStatus();
            
            // Validate status transition
            if (!isValidTransition(previousStatus, newStatus)) {
                log.warn("Invalid status transition from {} to {}", previousStatus, newStatus);
                return CommandResult.failure(
                    String.format("Invalid status transition from %s to %s", previousStatus, newStatus)
                );
            }
            
            // Update status
            order.updateStatus(newStatus);
            orderRepository.save(order);
            
            log.info("Order {} status updated from {} to {}", 
                order.getId(), previousStatus, newStatus);
            return CommandResult.success("Order status updated successfully", order);
            
        } catch (Exception e) {
            log.error("Error updating order status: {}", e.getMessage(), e);
            return CommandResult.failure("Error updating status: " + e.getMessage());
        }
    }
    
    @Override
    public CommandResult undo() {
        log.info("Undoing UpdateOrderStatusCommand for order ID: {}", order.getId());
        
        if (previousStatus == null) {
            return CommandResult.failure("Cannot undo: No previous status saved");
        }
        
        try {
            order.updateStatus(previousStatus);
            orderRepository.save(order);
            log.info("Order {} status restored to: {}", order.getId(), previousStatus);
            return CommandResult.success("Order status restored", order);
        } catch (Exception e) {
            log.error("Error undoing status update: {}", e.getMessage(), e);
            return CommandResult.failure("Error undoing status update: " + e.getMessage());
        }
    }
    
    /**
     * Validate if status transition is allowed
     */
    private boolean isValidTransition(OrderStatus from, OrderStatus to) {
        // Cannot transition from terminal states
        if (from == OrderStatus.DELIVERED || from == OrderStatus.CANCELLED) {
            return false;
        }
        
        // Define valid transitions
        return switch (from) {
            case PENDING -> to == OrderStatus.CONFIRMED || to == OrderStatus.CANCELLED;
            case CONFIRMED -> to == OrderStatus.PREPARING || to == OrderStatus.CANCELLED;
            case PREPARING -> to == OrderStatus.READY || to == OrderStatus.CANCELLED;
            case READY -> to == OrderStatus.OUT_FOR_DELIVERY || to == OrderStatus.CANCELLED;
            case OUT_FOR_DELIVERY -> to == OrderStatus.DELIVERED;
            default -> false;
        };
    }
    
    @Override
    public Order getOrder() {
        return order;
    }
    
    @Override
    public String getDescription() {
        return String.format("Update Order #%d status to %s", order.getId(), newStatus);
    }
}

