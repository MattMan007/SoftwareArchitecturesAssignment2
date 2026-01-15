package com.restaurant.pattern.chainofresponsibility;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Validates order amount
 * Third handler in the chain
 */
@Slf4j
@Component
public class OrderAmountValidationHandler extends OrderValidationHandler {
    
    @Value("${restaurant.order.min-amount:5.0}")
    private double minAmount;
    
    @Override
    protected ValidationResult doValidate(Order order) {
        log.debug("Validating order amount for order {}", order.getId());
        
        // Recalculate total to ensure accuracy
        order.calculateTotal();
        
        // Check minimum order amount
        if (order.getTotalAmount() < minAmount) {
            return ValidationResult.failure(
                String.format("Order total ($%.2f) is below minimum amount ($%.2f)", 
                    order.getTotalAmount(), minAmount)
            );
        }
        
        // Check for reasonable maximum (prevent errors)
        if (order.getTotalAmount() > 100000) {
            return ValidationResult.failure("Order total exceeds maximum allowed amount");
        }
        
        log.info("Order amount validated successfully for order {}: ${}", 
            order.getId(), order.getTotalAmount());
        return ValidationResult.success();
    }
}

