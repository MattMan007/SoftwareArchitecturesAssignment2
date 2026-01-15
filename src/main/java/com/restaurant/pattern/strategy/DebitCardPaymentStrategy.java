package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Debit Card Payment Strategy
 * Processes payments via debit card
 */
@Slf4j
@Component
public class DebitCardPaymentStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResult processPayment(Order order) {
        log.info("Processing debit card payment for order {}", order.getId());
        
        if (!validatePaymentDetails(order)) {
            return PaymentResult.failure("Invalid debit card details", "DEBIT_CARD");
        }
        
        try {
            // Simulate debit card processing
            log.debug("Connecting to bank...");
            Thread.sleep(400); // Simulate network delay
            
            // Check sufficient funds (simulated)
            log.debug("Checking account balance for ${}", order.getTotalAmount());
            
            // Generate transaction ID
            String transactionId = "DB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Simulate 90% success rate (lower than credit card)
            if (Math.random() < 0.90) {
                log.info("Debit card payment successful for order {}: {}", 
                    order.getId(), transactionId);
                
                return PaymentResult.success(
                    "Payment processed successfully",
                    transactionId,
                    order.getTotalAmount(),
                    "DEBIT_CARD"
                );
            } else {
                log.warn("Debit card payment declined for order {} - insufficient funds", 
                    order.getId());
                return PaymentResult.failure("Insufficient funds", "DEBIT_CARD");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
            return PaymentResult.failure("Payment processing error", "DEBIT_CARD");
        } catch (Exception e) {
            log.error("Error processing debit card payment: {}", e.getMessage(), e);
            return PaymentResult.failure("Payment processing error: " + e.getMessage(), "DEBIT_CARD");
        }
    }
    
    @Override
    public boolean validatePaymentDetails(Order order) {
        log.debug("Validating debit card details for order {}", order.getId());
        
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            log.warn("Invalid payment amount: {}", order.getTotalAmount());
            return false;
        }
        
        return true;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Debit Card";
    }
    
    @Override
    public boolean supports(String paymentMethod) {
        return "DEBIT_CARD".equalsIgnoreCase(paymentMethod);
    }
}

