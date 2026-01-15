package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Payment Context - Selects and executes appropriate payment strategy
 * 
 * Pattern: Strategy
 * Role: Context
 */
@Slf4j
@Component
public class PaymentContext {
    
    private final List<PaymentStrategy> paymentStrategies;
    
    public PaymentContext(List<PaymentStrategy> paymentStrategies) {
        this.paymentStrategies = paymentStrategies;
        log.info("Payment Context initialized with {} strategies", paymentStrategies.size());
    }
    
    /**
     * Execute payment using the appropriate strategy
     */
    public PaymentResult executePayment(Order order) {
        log.info("Executing payment for order {} using method: {}", 
            order.getId(), order.getPaymentMethod());
        
        // Find appropriate strategy
        PaymentStrategy strategy = findStrategy(order.getPaymentMethod());
        
        if (strategy == null) {
            log.error("No payment strategy found for method: {}", order.getPaymentMethod());
            return PaymentResult.failure(
                "Unsupported payment method: " + order.getPaymentMethod(),
                order.getPaymentMethod()
            );
        }
        
        log.debug("Using strategy: {}", strategy.getPaymentMethodName());
        
        // Execute payment
        return strategy.processPayment(order);
    }
    
    /**
     * Validate payment details using the appropriate strategy
     */
    public boolean validatePayment(Order order) {
        PaymentStrategy strategy = findStrategy(order.getPaymentMethod());
        
        if (strategy == null) {
            log.warn("No payment strategy found for validation: {}", order.getPaymentMethod());
            return false;
        }
        
        return strategy.validatePaymentDetails(order);
    }
    
    /**
     * Find the appropriate payment strategy
     */
    private PaymentStrategy findStrategy(String paymentMethod) {
        return paymentStrategies.stream()
            .filter(strategy -> strategy.supports(paymentMethod))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Get list of supported payment methods
     */
    public List<String> getSupportedPaymentMethods() {
        return paymentStrategies.stream()
            .map(PaymentStrategy::getPaymentMethodName)
            .toList();
    }
}

