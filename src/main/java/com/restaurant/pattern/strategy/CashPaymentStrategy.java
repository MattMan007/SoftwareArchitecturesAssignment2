package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Cash Payment Strategy
 * Handles cash on delivery payments
 */
@Slf4j
@Component
public class CashPaymentStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResult processPayment(Order order) {
        log.info("Processing cash payment for order {}", order.getId());
        
        if (!validatePaymentDetails(order)) {
            return PaymentResult.failure("Invalid cash payment details", "CASH");
        }
        
        try {
            // Cash payment is always successful at this stage
            // Actual payment will be collected on delivery
            log.debug("Marking order {} for cash on delivery", order.getId());
            
            // Generate transaction ID
            String transactionId = "CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            log.info("Cash payment registered for order {}: {}", order.getId(), transactionId);
            
            return PaymentResult.success(
                "Cash on delivery registered. Payment will be collected upon delivery.",
                transactionId,
                order.getTotalAmount(),
                "CASH"
            );
            
        } catch (Exception e) {
            log.error("Error processing cash payment: {}", e.getMessage(), e);
            return PaymentResult.failure("Payment processing error: " + e.getMessage(), "CASH");
        }
    }
    
    @Override
    public boolean validatePaymentDetails(Order order) {
        log.debug("Validating cash payment for order {}", order.getId());
        
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            log.warn("Invalid payment amount: {}", order.getTotalAmount());
            return false;
        }
        
        // Cash has a maximum limit
        if (order.getTotalAmount() > 500) {
            log.warn("Cash payment amount exceeds maximum limit: ${}", order.getTotalAmount());
            return false;
        }
        
        // Delivery address is required for cash payments
        if (order.getDeliveryAddress() == null || order.getDeliveryAddress().trim().isEmpty()) {
            log.warn("Delivery address required for cash payment");
            return false;
        }
        
        return true;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Cash on Delivery";
    }
    
    @Override
    public boolean supports(String paymentMethod) {
        return "CASH".equalsIgnoreCase(paymentMethod);
    }
}

