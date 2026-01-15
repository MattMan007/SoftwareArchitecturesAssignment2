package com.restaurant.pattern.chainofresponsibility;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Result object for validation operations
 */
@Data
@AllArgsConstructor
public class ValidationResult {
    
    private boolean valid;
    private String message;
    
    /**
     * Create a successful validation result
     */
    public static ValidationResult success() {
        return new ValidationResult(true, "Validation successful");
    }
    
    /**
     * Create a failed validation result with message
     */
    public static ValidationResult failure(String message) {
        return new ValidationResult(false, message);
    }
}

