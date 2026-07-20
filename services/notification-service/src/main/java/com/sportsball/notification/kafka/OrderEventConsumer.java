package com.sportsball.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportsball.notification.events.OrderCreatedEvent;
import com.sportsball.notification.store.NotificationStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Simulates sending a "we received your order" email the moment an order
 * is placed, before inventory has even had a chance to confirm it.
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationStore notificationStore;

    public OrderEventConsumer(ObjectMapper objectMapper, NotificationStore notificationStore) {
        this.objectMapper = objectMapper;
        this.notificationStore = notificationStore;
    }

    @KafkaListener(topics = "${topics.order-events}", groupId = "notification-service-group")
    public void onOrderCreated(String message) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
            String text = "Hi " + event.customerName() + ", we received your order #" + event.orderId()
                    + " (" + event.items().size() + " item(s)) and we're checking stock now.";
            notificationStore.add(event.orderId(), "ORDER_RECEIVED", text);
            log.info("[SIMULATED EMAIL to {}] {}", event.customerEmail(), text);
        } catch (Exception e) {
            log.error("Failed to process order-events message: {}", message, e);
        }
    }
}
