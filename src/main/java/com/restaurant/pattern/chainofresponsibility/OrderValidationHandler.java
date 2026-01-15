package com.restaurant.pattern.chainofresponsibility;

import com.restaurant.entity.Order;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * Abstract base class for Chain of Responsibility pattern
 * Each handler validates a specific aspect of the order
 * 
 * Pattern: Chain of Responsibility
 * Purpose: Pass order validation through a chain of handlers
 */
@Slf4j
@Setter
public abstract class OrderValidationHandler {
    
    protected OrderValidationHandler nextHandler;
    
    /**
     * Template method that defines the validation flow
     */
    public ValidationResult validate(Order order) {
        log.debug("Handler {} validating order {}", this.getClass().getSimpleName(), order.getId());
        
        // Perform this handler's validation
        ValidationResult result = doValidate(order);
        
        // If validation fails, return immediately
        if (!result.isValid()) {
            log.warn("Validation failed at {}: {}", this.getClass().getSimpleName(), result.getMessage());
            return result;
        }
        
        // If there's a next handler, pass the order to it
        if (nextHandler != null) {
            return nextHandler.validate(order);
        }
        
        // All validations passed
        log.info("Order {} passed all validations", order.getId());
        return ValidationResult.success();
    }
    
    /**
     * Abstract method to be implemented by concrete handlers
     */
    protected abstract ValidationResult doValidate(Order order);
    
    /**
     * Helper method to chain handlers fluently
     */
    public OrderValidationHandler linkWith(OrderValidationHandler next) {
        this.nextHandler = next;
        return next;
    }
}

