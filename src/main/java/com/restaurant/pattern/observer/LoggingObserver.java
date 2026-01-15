package com.restaurant.pattern.observer;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logging Observer
 * Logs all order events to the system log
 */
@Slf4j
@Component
public class LoggingObserver implements OrderObserver {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        log.info("📝 [{}] Order #{} status changed: {} -> {} | Customer: {} | Total: ${}",
            timestamp, order.getId(), oldStatus, newStatus, 
            order.getCustomerName(), order.getTotalAmount());
    }
    
    @Override
    public void onOrderPlaced(Order order) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        log.info("📝 [{}] New order placed: #{} | Customer: {} | Items: {} | Total: ${}",
            timestamp, order.getId(), order.getCustomerName(), 
            order.getItems().size(), order.getTotalAmount());
    }
    
    @Override
    public void onOrderCancelled(Order order) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        log.info("📝 [{}] Order cancelled: #{} | Customer: {} | Total: ${}",
            timestamp, order.getId(), order.getCustomerName(), order.getTotalAmount());
    }
    
    @Override
    public String getObserverName() {
        return "LoggingObserver";
    }
}

