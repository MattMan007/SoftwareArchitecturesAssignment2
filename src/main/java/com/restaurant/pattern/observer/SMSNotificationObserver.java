package com.restaurant.pattern.observer;

import com.restaurant.entity.Order;
import com.restaurant.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * SMS Notification Observer
 * Sends SMS notifications when order status changes
 */
@Slf4j
@Component
public class SMSNotificationObserver implements OrderObserver {
    
    @Value("${restaurant.notification.sms.enabled:true}")
    private boolean smsEnabled;
    
    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (!smsEnabled || order.getCustomerPhone() == null) {
            return;
        }
        
        log.info("📱 Sending SMS to {} about order {} status change: {} -> {}", 
            order.getCustomerPhone(), order.getId(), oldStatus, newStatus);
        
        String message = buildStatusChangeMessage(order, newStatus);
        sendSMS(order.getCustomerPhone(), message);
    }
    
    @Override
    public void onOrderPlaced(Order order) {
        if (!smsEnabled || order.getCustomerPhone() == null) {
            return;
        }
        
        log.info("📱 Sending order confirmation SMS to {} for order {}", 
            order.getCustomerPhone(), order.getId());
        
        String message = String.format(
            "Order #%d confirmed! Total: $%.2f. We'll notify you of updates.",
            order.getId(), order.getTotalAmount()
        );
        
        sendSMS(order.getCustomerPhone(), message);
    }
    
    @Override
    public void onOrderCancelled(Order order) {
        if (!smsEnabled || order.getCustomerPhone() == null) {
            return;
        }
        
        log.info("📱 Sending cancellation SMS to {} for order {}", 
            order.getCustomerPhone(), order.getId());
        
        String message = String.format("Order #%d has been cancelled.", order.getId());
        sendSMS(order.getCustomerPhone(), message);
    }
    
    private void sendSMS(String phoneNumber, String message) {
        // Simulate SMS sending (in real app, use Twilio or similar service)
        log.info("SMS sent to: {}", phoneNumber);
        log.debug("Message: {}", message);
    }
    
    private String buildStatusChangeMessage(Order order, OrderStatus newStatus) {
        return String.format("Order #%d: %s", order.getId(), newStatus.getDescription());
    }
    
    @Override
    public String getObserverName() {
        return "SMSNotificationObserver";
    }
}

