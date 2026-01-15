package com.restaurant.pattern.observer;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;

/**
 * Observer Interface for Order notifications
 * 
 * Pattern: Observer
 * Purpose: Allow objects to be notified of order status changes
 */
public interface OrderObserver {
    
    /**
     * Called when order status changes
     */
    void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
    
    /**
     * Called when a new order is placed
     */
    void onOrderPlaced(Order order);
    
    /**
     * Called when an order is cancelled
     */
    void onOrderCancelled(Order order);
    
    /**
     * Get observer name for logging
     */
    String getObserverName();
}

