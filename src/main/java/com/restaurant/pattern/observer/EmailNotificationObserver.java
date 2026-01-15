package com.restaurant.pattern.observer;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Email Notification Observer
 * Sends email notifications when order status changes
 */
@Slf4j
@Component
public class EmailNotificationObserver implements OrderObserver {
    
    @Value("${restaurant.notification.email.enabled:true}")
    private boolean emailEnabled;
    
    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (!emailEnabled) {
            log.debug("Email notifications disabled");
            return;
        }
        
        log.info("📧 Sending email to {} about order {} status change: {} -> {}", 
            order.getCustomerEmail(), order.getId(), oldStatus, newStatus);
        
        // Simulate email sending
        String subject = String.format("Order #%d Status Update", order.getId());
        String body = buildEmailBody(order, oldStatus, newStatus);
        
        sendEmail(order.getCustomerEmail(), subject, body);
    }
    
    @Override
    public void onOrderPlaced(Order order) {
        if (!emailEnabled) {
            return;
        }
        
        log.info("📧 Sending order confirmation email to {} for order {}", 
            order.getCustomerEmail(), order.getId());
        
        String subject = String.format("Order Confirmation #%d", order.getId());
        String body = buildOrderConfirmationEmail(order);
        
        sendEmail(order.getCustomerEmail(), subject, body);
    }
    
    @Override
    public void onOrderCancelled(Order order) {
        if (!emailEnabled) {
            return;
        }
        
        log.info("📧 Sending cancellation email to {} for order {}", 
            order.getCustomerEmail(), order.getId());
        
        String subject = String.format("Order #%d Cancelled", order.getId());
        String body = buildCancellationEmail(order);
        
        sendEmail(order.getCustomerEmail(), subject, body);
    }
    
    private void sendEmail(String to, String subject, String body) {
        // Simulate email sending (in real app, use JavaMailSender)
        log.info("Email sent to: {}", to);
        log.debug("Subject: {}", subject);
        log.debug("Body: {}", body);
    }
    
    private String buildEmailBody(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        return String.format("""
            Dear %s,
            
            Your order #%d status has been updated:
            Previous Status: %s
            New Status: %s
            
            Order Total: $%.2f
            
            Thank you for your order!
            """, 
            order.getCustomerName(), order.getId(), 
            oldStatus.getDescription(), newStatus.getDescription(),
            order.getTotalAmount());
    }
    
    private String buildOrderConfirmationEmail(Order order) {
        return String.format("""
            Dear %s,
            
            Thank you for your order!
            
            Order ID: #%d
            Total Amount: $%.2f
            Items: %d
            
            We'll notify you when your order status changes.
            """,
            order.getCustomerName(), order.getId(), 
            order.getTotalAmount(), order.getItems().size());
    }
    
    private String buildCancellationEmail(Order order) {
        return String.format("""
            Dear %s,
            
            Your order #%d has been cancelled.
            
            If you have any questions, please contact us.
            """,
            order.getCustomerName(), order.getId());
    }
    
    @Override
    public String getObserverName() {
        return "EmailNotificationObserver";
    }
}

