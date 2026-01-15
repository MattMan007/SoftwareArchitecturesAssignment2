package com.restaurant.pattern.strategy;

import com.restaurant.entity.Order;

/**
 * Strategy Interface for Payment Processing
 * 
 * Pattern: Strategy
 * Purpose: Define a family of payment algorithms and make them interchangeable
 */
public interface PaymentStrategy {
    
    /**
     * Process payment for an order
     * @param order The order to process payment for
     * @return PaymentResult containing success status and details
     */
    PaymentResult processPayment(Order order);
    
    /**
     * Validate payment details before processing
     * @param order The order to validate
     * @return true if payment details are valid
     */
    boolean validatePaymentDetails(Order order);
    
    /**
     * Get payment method name
     */
    String getPaymentMethodName();
    
    /**
     * Check if this strategy supports the given payment method
     */
    boolean supports(String paymentMethod);
}

