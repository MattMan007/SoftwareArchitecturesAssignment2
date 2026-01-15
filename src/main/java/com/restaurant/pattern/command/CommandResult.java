package com.restaurant.pattern.command;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Result object for command execution
 */
@Data
@AllArgsConstructor
public class CommandResult {
    
    private boolean success;
    private String message;
    private Object data;
    
    public static CommandResult success(String message) {
        return new CommandResult(true, message, null);
    }
    
    public static CommandResult success(String message, Object data) {
        return new CommandResult(true, message, data);
    }
    
    public static CommandResult failure(String message) {
        return new CommandResult(false, message, null);
    }
}

