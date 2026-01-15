package com.restaurant.pattern.chainofresponsibility;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Validates order items
 * Second handler in the chain
 */
@Slf4j
@Component
public class OrderItemsValidationHandler extends OrderValidationHandler {
    
    @Value("${restaurant.order.max-items:20}")
    private int maxItems;
    
    @Override
    protected ValidationResult doValidate(Order order) {
        log.debug("Validating order items for order {}", order.getId());
        
        // Check if order has items
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return ValidationResult.failure("Order must contain at least one item");
        }
        
        // Check maximum number of items
        if (order.getItems().size() > maxItems) {
            return ValidationResult.failure("Order cannot contain more than " + maxItems + " items");
        }
        
        // Validate each item
        for (OrderItem item : order.getItems()) {
            // Check item name
            if (item.getItemName() == null || item.getItemName().trim().isEmpty()) {
                return ValidationResult.failure("Item name is required");
            }
            
            // Check quantity
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                return ValidationResult.failure("Item quantity must be at least 1");
            }
            
            if (item.getQuantity() > 50) {
                return ValidationResult.failure("Item quantity cannot exceed 50");
            }
            
            // Check price
            if (item.getPrice() == null || item.getPrice() <= 0) {
                return ValidationResult.failure("Item price must be greater than 0");
            }
            
            if (item.getPrice() > 10000) {
                return ValidationResult.failure("Item price cannot exceed 10000");
            }
        }
        
        log.info("Order items validated successfully for order {}", order.getId());
        return ValidationResult.success();
    }
}

