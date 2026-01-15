package com.restaurant.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity - Represents a restaurant order
 * Persisted in H2 database
 */
@Slf4j
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String customerName;
    
    @Column(nullable = false)
    private String customerEmail;
    
    private String customerPhone;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(nullable = false)
    @Builder.Default
    private Double totalAmount = 0.0;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime updatedAt;
    
    @Column
    private String paymentMethod;
    
    @Column
    private String deliveryAddress;
    
    @Column(length = 1000)
    private String specialInstructions;
    
    /**
     * Add an item to the order
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        calculateTotal();
        log.debug("Added item {} to order {}", item.getItemName(), this.id);
    }
    
    /**
     * Remove an item from the order
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        calculateTotal();
        log.debug("Removed item {} from order {}", item.getItemName(), this.id);
    }
    
    /**
     * Calculate total amount based on items
     */
    public void calculateTotal() {
        this.totalAmount = items.stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
        log.debug("Order {} total calculated: ${}", this.id, this.totalAmount);
    }
    
    /**
     * Update order status
     */
    public void updateStatus(OrderStatus newStatus) {
        OrderStatus oldStatus = this.status;
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
        log.info("Order {} status changed from {} to {}", this.id, oldStatus, newStatus);
    }
    
    /**
     * Check if order can be modified
     */
    public boolean isModifiable() {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
    
    /**
     * Check if order can be cancelled
     */
    public boolean isCancellable() {
        return status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
    }
}

