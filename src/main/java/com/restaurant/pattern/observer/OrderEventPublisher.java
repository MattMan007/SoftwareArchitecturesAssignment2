package com.restaurant.pattern.observer;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject/Publisher in the Observer pattern
 * Manages observers and notifies them of order events
 * 
 * Pattern: Observer
 * Role: Subject/Publisher
 */
@Slf4j
@Component
public class OrderEventPublisher {
    
    private final List<OrderObserver> observers = new ArrayList<>();
    
    /**
     * Register an observer
     */
    public void addObserver(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            log.info("Observer registered: {}", observer.getObserverName());
        }
    }
    
    /**
     * Unregister an observer
     */
    public void removeObserver(OrderObserver observer) {
        if (observers.remove(observer)) {
            log.info("Observer unregistered: {}", observer.getObserverName());
        }
    }
    
    /**
     * Notify all observers of order status change
     */
    public void notifyOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        log.debug("Notifying {} observers of order {} status change", observers.size(), order.getId());
        
        for (OrderObserver observer : observers) {
            try {
                observer.onOrderStatusChanged(order, oldStatus, newStatus);
            } catch (Exception e) {
                log.error("Error notifying observer {}: {}", 
                    observer.getObserverName(), e.getMessage(), e);
            }
        }
    }
    
    /**
     * Notify all observers of new order
     */
    public void notifyOrderPlaced(Order order) {
        log.debug("Notifying {} observers of new order {}", observers.size(), order.getId());
        
        for (OrderObserver observer : observers) {
            try {
                observer.onOrderPlaced(order);
            } catch (Exception e) {
                log.error("Error notifying observer {}: {}", 
                    observer.getObserverName(), e.getMessage(), e);
            }
        }
    }
    
    /**
     * Notify all observers of order cancellation
     */
    public void notifyOrderCancelled(Order order) {
        log.debug("Notifying {} observers of order {} cancellation", observers.size(), order.getId());
        
        for (OrderObserver observer : observers) {
            try {
                observer.onOrderCancelled(order);
            } catch (Exception e) {
                log.error("Error notifying observer {}: {}", 
                    observer.getObserverName(), e.getMessage(), e);
            }
        }
    }
    
    /**
     * Get number of registered observers
     */
    public int getObserverCount() {
        return observers.size();
    }
    
    /**
     * Get list of observer names
     */
    public List<String> getObserverNames() {
        return observers.stream()
            .map(OrderObserver::getObserverName)
            .toList();
    }
}

