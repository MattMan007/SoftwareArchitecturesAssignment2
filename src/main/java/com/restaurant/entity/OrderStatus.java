package com.restaurant.entity;

/**
 * Order Status Enum
 * Represents the lifecycle of an order
 */
public enum OrderStatus {
    PENDING("Order received, awaiting validation"),
    CONFIRMED("Order confirmed, preparing"),
    PREPARING("Order is being prepared"),
    READY("Order is ready for delivery/pickup"),
    OUT_FOR_DELIVERY("Order is out for delivery"),
    DELIVERED("Order has been delivered"),
    CANCELLED("Order has been cancelled");
    
    private final String description;
    
    OrderStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}

