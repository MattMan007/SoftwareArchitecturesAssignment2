package com.restaurant.pattern.chainofresponsibility;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validates customer information
 * First handler in the chain
 */
@Slf4j
@Component
public class CustomerInfoValidationHandler extends OrderValidationHandler {
    
    @Override
    protected ValidationResult doValidate(Order order) {
        log.debug("Validating customer information for order {}", order.getId());
        
        // Check customer name
        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            return ValidationResult.failure("Customer name is required");
        }
        
        if (order.getCustomerName().length() < 2) {
            return ValidationResult.failure("Customer name must be at least 2 characters");
        }
        
        // Check customer email
        if (order.getCustomerEmail() == null || order.getCustomerEmail().trim().isEmpty()) {
            return ValidationResult.failure("Customer email is required");
        }
        
        if (!order.getCustomerEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ValidationResult.failure("Invalid email format");
        }
        
        // Check customer phone (optional but validate format if provided)
        if (order.getCustomerPhone() != null && !order.getCustomerPhone().isEmpty()) {
            if (!order.getCustomerPhone().matches("^\\+?[0-9]{10,15}$")) {
                return ValidationResult.failure("Invalid phone number format");
            }
        }
        
        log.info("Customer information validated successfully for order {}", order.getId());
        return ValidationResult.success();
    }
}

