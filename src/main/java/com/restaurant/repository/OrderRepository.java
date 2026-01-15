package com.restaurant.repository;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Order entity
 * Provides CRUD operations and custom queries
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find orders by customer email
     */
    List<Order> findByCustomerEmail(String customerEmail);
    
    /**
     * Find orders by status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find orders by customer name containing (case-insensitive)
     */
    List<Order> findByCustomerNameContainingIgnoreCase(String customerName);
    
    /**
     * Find orders created after a specific date
     */
    List<Order> findByCreatedAtAfter(LocalDateTime dateTime);
    
    /**
     * Find orders by status and created after date
     */
    List<Order> findByStatusAndCreatedAtAfter(OrderStatus status, LocalDateTime dateTime);
    
    /**
     * Find orders with total amount greater than specified value
     */
    @Query("SELECT o FROM Order o WHERE o.totalAmount > :amount")
    List<Order> findOrdersWithTotalGreaterThan(@Param("amount") Double amount);
    
    /**
     * Count orders by status
     */
    Long countByStatus(OrderStatus status);
    
    /**
     * Find recent orders (last N hours)
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :since ORDER BY o.createdAt DESC")
    List<Order> findRecentOrders(@Param("since") LocalDateTime since);
    
    /**
     * Find orders by payment method
     */
    List<Order> findByPaymentMethod(String paymentMethod);
}

