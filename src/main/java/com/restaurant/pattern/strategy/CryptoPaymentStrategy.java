package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Cryptocurrency Payment Strategy
 * Processes payments via cryptocurrency (Bitcoin, Ethereum, etc.)
 */
@Slf4j
@Component
public class CryptoPaymentStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResult processPayment(Order order) {
        log.info("Processing cryptocurrency payment for order {}", order.getId());
        
        if (!validatePaymentDetails(order)) {
            return PaymentResult.failure("Invalid cryptocurrency wallet", "CRYPTO");
        }
        
        try {
            // Simulate blockchain transaction
            log.debug("Initiating blockchain transaction...");
            Thread.sleep(1000); // Blockchain confirmation takes longer
            
            log.debug("Waiting for blockchain confirmation for ${}", order.getTotalAmount());
            
            // Generate transaction ID (simulating blockchain hash)
            String transactionId = "CRYPTO-" + UUID.randomUUID().toString().substring(0, 16).toUpperCase();
            
            // Simulate 85% success rate (crypto can be volatile)
            if (Math.random() < 0.85) {
                log.info("Cryptocurrency payment successful for order {}: {}", 
                    order.getId(), transactionId);
                
                return PaymentResult.success(
                    "Cryptocurrency payment confirmed on blockchain",
                    transactionId,
                    order.getTotalAmount(),
                    "CRYPTO"
                );
            } else {
                log.warn("Cryptocurrency payment failed for order {} - transaction timeout", 
                    order.getId());
                return PaymentResult.failure("Blockchain transaction timeout", "CRYPTO");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
            return PaymentResult.failure("Payment processing error", "CRYPTO");
        } catch (Exception e) {
            log.error("Error processing cryptocurrency payment: {}", e.getMessage(), e);
            return PaymentResult.failure("Payment processing error: " + e.getMessage(), "CRYPTO");
        }
    }
    
    @Override
    public boolean validatePaymentDetails(Order order) {
        log.debug("Validating cryptocurrency wallet for order {}", order.getId());
        
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            log.warn("Invalid payment amount: {}", order.getTotalAmount());
            return false;
        }
        
        // Crypto payments have minimum and maximum limits
        if (order.getTotalAmount() < 10) {
            log.warn("Cryptocurrency payment below minimum: ${}", order.getTotalAmount());
            return false;
        }
        
        if (order.getTotalAmount() > 10000) {
            log.warn("Cryptocurrency payment exceeds maximum: ${}", order.getTotalAmount());
            return false;
        }
        
        return true;
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Cryptocurrency";
    }
    
    @Override
    public boolean supports(String paymentMethod) {
        return "CRYPTO".equalsIgnoreCase(paymentMethod) || 
               "CRYPTOCURRENCY".equalsIgnoreCase(paymentMethod);
    }
}

