package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * PayPal Payment Strategy
 * Processes payments via PayPal
 */
@Slf4j
@Component
public class PayPalPaymentStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResult processPayment(Order order) {
        log.info("Processing PayPal payment for order {}", order.getId());
        
        if (!validatePaymentDetails(order)) {
            return PaymentResult.failure("Invalid PayPal account", "PAYPAL");
        }
        
        try {
            // Simulate PayPal OAuth and processing
            log.debug("Authenticating with PayPal...");
            Thread.sleep(600); // Simulate OAuth flow
            
            log.debug("Processing PayPal payment of ${} for order {}", 
                order.getTotalAmount(), order.getId());
            
            // Generate transaction ID
            String transactionId = "PP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Simulate 98% success rate (PayPal is very reliable)
            if (Math.random() < 0.98) {
                log.info("PayPal payment successful for order {}: {}", 
                    order.getId(), transactionId);
                
                return PaymentResult.success(
                    "Payment processed successfully via PayPal",
                    transactionId,
                    order.getTotalAmount(),
                    "PAYPAL"
                );
            } else {
                log.warn("PayPal payment failed for order {}", order.getId());
                return PaymentResult.failure("PayPal transaction failed", "PAYPAL");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
            return PaymentResult.failure("Payment processing error", "PAYPAL");
        } catch (Exception e) {
            log.error("Error processing PayPal payment: {}", e.getMessage(), e);
            return PaymentResult.failure("Payment processing error: " + e.getMessage(), "PAYPAL");
        }
    }
    
    @Override
    public boolean validatePaymentDetails(Order order) {
        log.debug("Validating PayPal account for order {}", order.getId());
        
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            log.warn("Invalid payment amount: {}", order.getTotalAmount());
            return false;
        }
        
        if (order.getCustomerEmail() == null || !order.getCustomerEmail().contains("@")) {
            log.warn("Invalid email for PayPal payment");
            return false;
        }
        
        return true;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "PayPal";
    }
    
    @Override
    public boolean supports(String paymentMethod) {
        return "PAYPAL".equalsIgnoreCase(paymentMethod);
    }
}

