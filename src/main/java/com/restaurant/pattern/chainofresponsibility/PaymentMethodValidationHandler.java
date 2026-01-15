package com.restaurant.pattern.chainofresponsibility;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Validates payment method
 * Fourth handler in the chain
 */
@Slf4j
@Component
public class PaymentMethodValidationHandler extends OrderValidationHandler {
    
    private static final List<String> VALID_PAYMENT_METHODS = Arrays.asList(
        "CREDIT_CARD", "DEBIT_CARD", "PAYPAL", "CASH", "CRYPTO"
    );
    
    @Override
    protected ValidationResult doValidate(Order order) {
        log.debug("Validating payment method for order {}", order.getId());
        
        // Check if payment method is specified
        if (order.getPaymentMethod() == null || order.getPaymentMethod().trim().isEmpty()) {
            return ValidationResult.failure("Payment method is required");
        }
        
        // Check if payment method is valid
        String paymentMethod = order.getPaymentMethod().toUpperCase();
        if (!VALID_PAYMENT_METHODS.contains(paymentMethod)) {
            return ValidationResult.failure(
                "Invalid payment method. Accepted methods: " + String.join(", ", VALID_PAYMENT_METHODS)
            );
        }
        
        // Normalize payment method
        order.setPaymentMethod(paymentMethod);
        
        log.info("Payment method validated successfully for order {}: {}", 
            order.getId(), order.getPaymentMethod());
        return ValidationResult.success();
    }
}

