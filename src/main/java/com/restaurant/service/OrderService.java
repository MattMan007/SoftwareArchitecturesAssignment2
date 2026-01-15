package com.restaurant.service;

import com.restaurant.dto.OrderDTO;
import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import com.restaurant.pattern.chainofresponsibility.*;
import com.restaurant.pattern.command.*;
import com.restaurant.pattern.observer.OrderEventPublisher;
import com.restaurant.pattern.strategy.PaymentContext;
import com.restaurant.pattern.strategy.PaymentResult;
import com.restaurant.repository.OrderRepository;
import com.restaurant.util.OrderMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Order Service - Business Logic Layer
 * Orchestrates all design patterns
 */
@Slf4j
@Service
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CommandInvoker commandInvoker;
    private final OrderEventPublisher eventPublisher;
    private final PaymentContext paymentContext;
    
    // Chain of Responsibility handlers
    private final CustomerInfoValidationHandler customerInfoHandler;
    private final OrderItemsValidationHandler orderItemsHandler;
    private final OrderAmountValidationHandler orderAmountHandler;
    private final PaymentMethodValidationHandler paymentMethodHandler;
    
    private OrderValidationHandler validationChain;
    
    public OrderService(OrderRepository orderRepository,
                       CommandInvoker commandInvoker,
                       OrderEventPublisher eventPublisher,
                       PaymentContext paymentContext,
                       CustomerInfoValidationHandler customerInfoHandler,
                       OrderItemsValidationHandler orderItemsHandler,
                       OrderAmountValidationHandler orderAmountHandler,
                       PaymentMethodValidationHandler paymentMethodHandler) {
        this.orderRepository = orderRepository;
        this.commandInvoker = commandInvoker;
        this.eventPublisher = eventPublisher;
        this.paymentContext = paymentContext;
        this.customerInfoHandler = customerInfoHandler;
        this.orderItemsHandler = orderItemsHandler;
        this.orderAmountHandler = orderAmountHandler;
        this.paymentMethodHandler = paymentMethodHandler;
    }
    
    /**
     * Initialize the validation chain
     */
    @PostConstruct
    public void initializeValidationChain() {
        // Build the chain: Customer -> Items -> Amount -> Payment
        validationChain = customerInfoHandler;
        customerInfoHandler.linkWith(orderItemsHandler)
                          .linkWith(orderAmountHandler)
                          .linkWith(paymentMethodHandler);
        
        log.info("Validation chain initialized");
    }
    
    /**
     * Place a new order
     * Uses: Command Pattern, Chain of Responsibility, Observer Pattern, Strategy Pattern
     */
    public OrderDTO placeOrder(OrderDTO orderDTO) {
        log.info("Placing new order for customer: {}", orderDTO.getCustomerName());
        
        // Convert DTO to Entity
        Order order = OrderMapper.toEntity(orderDTO);
        
        // Create and execute PlaceOrderCommand
        PlaceOrderCommand command = new PlaceOrderCommand(order, orderRepository, validationChain);
        CommandResult result = commandInvoker.executeCommand(command);
        
        if (!result.isSuccess()) {
            log.error("Failed to place order: {}", result.getMessage());
            throw new RuntimeException("Order placement failed: " + result.getMessage());
        }
        
        Order savedOrder = (Order) result.getData();
        
        // Process payment using Strategy Pattern
        PaymentResult paymentResult = paymentContext.executePayment(savedOrder);
        
        if (!paymentResult.isSuccess()) {
            log.error("Payment failed for order {}: {}", savedOrder.getId(), paymentResult.getMessage());
            // Cancel the order
            commandInvoker.undoLastCommand();
            throw new RuntimeException("Payment failed: " + paymentResult.getMessage());
        }
        
        log.info("Payment successful for order {}: {}", savedOrder.getId(), paymentResult.getTransactionId());
        
        // Update order status to CONFIRMED
        savedOrder.updateStatus(OrderStatus.CONFIRMED);
        orderRepository.save(savedOrder);
        
        // Notify observers
        eventPublisher.notifyOrderPlaced(savedOrder);
        
        return OrderMapper.toDTO(savedOrder);
    }
    
    /**
     * Get all orders
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAll().stream()
            .map(OrderMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public Optional<OrderDTO> getOrderById(Long id) {
        log.debug("Fetching order by ID: {}", id);
        return orderRepository.findById(id)
            .map(OrderMapper::toDTO);
    }
    
    /**
     * Update order status
     * Uses: Command Pattern, Observer Pattern
     */
    public OrderDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        log.info("Updating order {} status to {}", id, newStatus);
        
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        
        OrderStatus oldStatus = order.getStatus();
        
        // Create and execute UpdateOrderStatusCommand
        UpdateOrderStatusCommand command = new UpdateOrderStatusCommand(order, newStatus, orderRepository);
        CommandResult result = commandInvoker.executeCommand(command);
        
        if (!result.isSuccess()) {
            log.error("Failed to update order status: {}", result.getMessage());
            throw new RuntimeException("Status update failed: " + result.getMessage());
        }
        
        Order updatedOrder = (Order) result.getData();
        
        // Notify observers of status change
        eventPublisher.notifyOrderStatusChanged(updatedOrder, oldStatus, newStatus);
        
        return OrderMapper.toDTO(updatedOrder);
    }
    
    /**
     * Cancel order
     * Uses: Command Pattern, Observer Pattern
     */
    public OrderDTO cancelOrder(Long id) {
        log.info("Cancelling order {}", id);
        
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        
        // Create and execute CancelOrderCommand
        CancelOrderCommand command = new CancelOrderCommand(order, orderRepository);
        CommandResult result = commandInvoker.executeCommand(command);
        
        if (!result.isSuccess()) {
            log.error("Failed to cancel order: {}", result.getMessage());
            throw new RuntimeException("Order cancellation failed: " + result.getMessage());
        }
        
        Order cancelledOrder = (Order) result.getData();
        
        // Notify observers
        eventPublisher.notifyOrderCancelled(cancelledOrder);
        
        return OrderMapper.toDTO(cancelledOrder);
    }
    
    /**
     * Get orders by customer email
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByCustomerEmail(String email) {
        log.debug("Fetching orders for customer: {}", email);
        return orderRepository.findByCustomerEmail(email).stream()
            .map(OrderMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get orders by status
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(OrderStatus status) {
        log.debug("Fetching orders with status: {}", status);
        return orderRepository.findByStatus(status).stream()
            .map(OrderMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get recent orders
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getRecentOrders(int hours) {
        log.debug("Fetching orders from last {} hours", hours);
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return orderRepository.findRecentOrders(since).stream()
            .map(OrderMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Undo last command
     */
    public String undoLastCommand() {
        log.info("Undoing last command");
        CommandResult result = commandInvoker.undoLastCommand();
        return result.getMessage();
    }
    
    /**
     * Get command history
     */
    public List<String> getCommandHistory() {
        return commandInvoker.getCommandHistory();
    }
}

