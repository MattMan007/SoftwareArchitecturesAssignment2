package com.restaurant.pattern.command;

import com.restaurant.entity.Order;

/**
 * Command Interface for Order operations
 * 
 * Pattern: Command
 * Purpose: Encapsulate order operations as objects
 * Allows for undo/redo, queuing, and logging of operations
 */
public interface OrderCommand {
    
    /**
     * Execute the command
     * @return CommandResult containing success status and message
     */
    CommandResult execute();
    
    /**
     * Undo the command (if supported)
     * @return CommandResult containing success status and message
     */
    CommandResult undo();
    
    /**
     * Get the order associated with this command
     */
    Order getOrder();
    
    /**
     * Get command description for logging
     */
    String getDescription();
}

