package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Credit Card Payment Strategy
 * Processes payments via credit card
 */
@Slf4j
@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResult processPayment(Order order) {
        log.info("Processing credit card payment for order {}", order.getId());
        
        if (!validatePaymentDetails(order)) {
            return PaymentResult.failure("Invalid credit card details", "CREDIT_CARD");
        }
        
        try {
            // Simulate credit card processing
            log.debug("Connecting to payment gateway...");
            Thread.sleep(500); // Simulate network delay
            
            // Simulate payment authorization
            log.debug("Authorizing payment of ${} for order {}", 
                order.getTotalAmount(), order.getId());
            
            // Generate transaction ID
            String transactionId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Simulate 95% success rate
            if (Math.random() < 0.95) {
                log.info("Credit card payment successful for order {}: {}", 
                    order.getId(), transactionId);
                
                return PaymentResult.success(
                    "Payment processed successfully",
                    transactionId,
                    order.getTotalAmount(),
                    "CREDIT_CARD"
                );
            } else {
                log.warn("Credit card payment declined for order {}", order.getId());
                return PaymentResult.failure("Payment declined by issuer", "CREDIT_CARD");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
            return PaymentResult.failure("Payment processing error", "CREDIT_CARD");
        } catch (Exception e) {
            log.error("Error processing credit card payment: {}", e.getMessage(), e);
            return PaymentResult.failure("Payment processing error: " + e.getMessage(), "CREDIT_CARD");
        }
    }
    
    @Override
    public boolean validatePaymentDetails(Order order) {
        // In real app, would validate card number, CVV, expiry date, etc.
        log.debug("Validating credit card details for order {}", order.getId());
        
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            log.warn("Invalid payment amount: {}", order.getTotalAmount());
            return false;
        }
        
        // Simulate validation
        return true;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Credit Card";
    }
    
    @Override
    public boolean supports(String paymentMethod) {
        return "CREDIT_CARD".equalsIgnoreCase(paymentMethod);
    }
}

