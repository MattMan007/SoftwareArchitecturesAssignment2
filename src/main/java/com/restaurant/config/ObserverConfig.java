package com.restaurant.config;

import com.restaurant.pattern.observer.EmailNotificationObserver;
import com.restaurant.pattern.observer.LoggingObserver;
import com.restaurant.pattern.observer.OrderEventPublisher;
import com.restaurant.pattern.observer.SMSNotificationObserver;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Observer Pattern
 * Registers all observers with the publisher
 */
@Slf4j
@Configuration
public class ObserverConfig {
    
    private final OrderEventPublisher eventPublisher;
    private final EmailNotificationObserver emailObserver;
    private final SMSNotificationObserver smsObserver;
    private final LoggingObserver loggingObserver;
    
    public ObserverConfig(OrderEventPublisher eventPublisher,
                         EmailNotificationObserver emailObserver,
                         SMSNotificationObserver smsObserver,
                         LoggingObserver loggingObserver) {
        this.eventPublisher = eventPublisher;
        this.emailObserver = emailObserver;
        this.smsObserver = smsObserver;
        this.loggingObserver = loggingObserver;
    }
    
    /**
     * Register all observers on application startup
     */
    @PostConstruct
    public void registerObservers() {
        log.info("Registering observers...");
        
        eventPublisher.addObserver(emailObserver);
        eventPublisher.addObserver(smsObserver);
        eventPublisher.addObserver(loggingObserver);
        
        log.info("Registered {} observers: {}", 
            eventPublisher.getObserverCount(),
            eventPublisher.getObserverNames());
    }
}

