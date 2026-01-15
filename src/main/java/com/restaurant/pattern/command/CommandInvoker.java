package com.restaurant.pattern.command;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Command Invoker - Executes commands and maintains history
 * Supports undo functionality
 * 
 * Pattern: Command
 * Role: Invoker
 */
@Slf4j
@Component
public class CommandInvoker {
    
    private final Stack<OrderCommand> commandHistory = new Stack<>();
    private final List<OrderCommand> executedCommands = new ArrayList<>();
    
    /**
     * Execute a command and add to history
     */
    public CommandResult executeCommand(OrderCommand command) {
        log.info("Invoking command: {}", command.getDescription());
        
        CommandResult result = command.execute();
        
        if (result.isSuccess()) {
            commandHistory.push(command);
            executedCommands.add(command);
            log.info("Command executed successfully: {}", command.getDescription());
        } else {
            log.warn("Command execution failed: {}", result.getMessage());
        }
        
        return result;
    }
    
    /**
     * Undo the last command
     */
    public CommandResult undoLastCommand() {
        if (commandHistory.isEmpty()) {
            log.warn("No commands to undo");
            return CommandResult.failure("No commands to undo");
        }
        
        OrderCommand lastCommand = commandHistory.pop();
        log.info("Undoing command: {}", lastCommand.getDescription());
        
        CommandResult result = lastCommand.undo();
        
        if (result.isSuccess()) {
            log.info("Command undone successfully: {}", lastCommand.getDescription());
        } else {
            // If undo fails, push command back to history
            commandHistory.push(lastCommand);
            log.error("Failed to undo command: {}", result.getMessage());
        }
        
        return result;
    }
    
    /**
     * Get command history
     */
    public List<String> getCommandHistory() {
        return executedCommands.stream()
            .map(OrderCommand::getDescription)
            .toList();
    }
    
    /**
     * Clear command history
     */
    public void clearHistory() {
        commandHistory.clear();
        executedCommands.clear();
        log.info("Command history cleared");
    }
    
    /**
     * Get number of commands that can be undone
     */
    public int getUndoableCommandsCount() {
        return commandHistory.size();
    }
}

