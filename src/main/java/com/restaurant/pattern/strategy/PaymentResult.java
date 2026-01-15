package com.restaurant.pattern.strategy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Result object for payment operations
 */
@Data
@AllArgsConstructor
@Builder
public class PaymentResult {
    
    private boolean success;
    private String message;
    private String transactionId;
    private Double amount;
    private String paymentMethod;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    public static PaymentResult success(String message, String transactionId, 
                                       Double amount, String paymentMethod) {
        return PaymentResult.builder()
            .success(true)
            .message(message)
            .transactionId(transactionId)
            .amount(amount)
            .paymentMethod(paymentMethod)
            .build();
    }
    
    public static PaymentResult failure(String message, String paymentMethod) {
        return PaymentResult.builder()
            .success(false)
            .message(message)
            .paymentMethod(paymentMethod)
            .build();
    }
}

