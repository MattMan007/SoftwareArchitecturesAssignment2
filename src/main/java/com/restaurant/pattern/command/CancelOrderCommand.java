package com.restaurant.pattern.command;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import com.restaurant.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Command to cancel an existing order
 */
@Slf4j
public class CancelOrderCommand implements OrderCommand {
    
    private final Order order;
    private final OrderRepository orderRepository;
    private OrderStatus previousStatus;
    
    public CancelOrderCommand(Order order, OrderRepository orderRepository) {
        this.order = order;
        this.orderRepository = orderRepository;
    }
    
    @Override
    public CommandResult execute() {
        log.info("Executing CancelOrderCommand for order ID: {}", order.getId());
        
        try {
            // Check if order can be cancelled
            if (!order.isCancellable()) {
                log.warn("Order {} cannot be cancelled (status: {})", order.getId(), order.getStatus());
                return CommandResult.failure("Order cannot be cancelled in current status: " + order.getStatus());
            }
            
            // Store previous status for undo
            previousStatus = order.getStatus();
            
            // Update status to cancelled
            order.updateStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            
            log.info("Order {} cancelled successfully", order.getId());
            return CommandResult.success("Order cancelled successfully", order);
            
        } catch (Exception e) {
            log.error("Error cancelling order: {}", e.getMessage(), e);
            return CommandResult.failure("Error cancelling order: " + e.getMessage());
        }
    }
    
    @Override
    public CommandResult undo() {
        log.info("Undoing CancelOrderCommand for order ID: {}", order.getId());
        
        if (previousStatus == null) {
            return CommandResult.failure("Cannot undo: No previous status saved");
        }
        
        try {
            order.updateStatus(previousStatus);
            orderRepository.save(order);
            log.info("Order {} cancellation undone, restored to status: {}", order.getId(), previousStatus);
            return CommandResult.success("Order cancellation undone", order);
        } catch (Exception e) {
            log.error("Error undoing order cancellation: {}", e.getMessage(), e);
            return CommandResult.failure("Error undoing cancellation: " + e.getMessage());
        }
    }
    
    @Override
    public Order getOrder() {
        return order;
    }
    
    @Override
    public String getDescription() {
        return "Cancel Order #" + order.getId();
    }
}

