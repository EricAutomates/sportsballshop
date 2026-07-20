package com.sportsball.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportsball.notification.events.InventoryUpdatedEvent;
import com.sportsball.notification.store.NotificationStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Simulates sending a follow-up email once inventory-service has decided
 * whether the order could actually be fulfilled.
 */
@Component
public class InventoryEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationStore notificationStore;

    public InventoryEventConsumer(ObjectMapper objectMapper, NotificationStore notificationStore) {
        this.objectMapper = objectMapper;
        this.notificationStore = notificationStore;
    }

    @KafkaListener(topics = "${topics.inventory-events}", groupId = "notification-service-group")
    public void onInventoryUpdated(String message) {
        try {
            InventoryUpdatedEvent event = objectMapper.readValue(message, InventoryUpdatedEvent.class);
            boolean confirmed = "CONFIRMED".equalsIgnoreCase(event.status());
            String text = confirmed
                    ? "Good news! Order #" + event.orderId() + " is confirmed and will ship soon."
                    : "Sorry, order #" + event.orderId() + " could not be fulfilled: " + event.reason();
            String type = confirmed ? "ORDER_CONFIRMED" : "ORDER_OUT_OF_STOCK";
            notificationStore.add(event.orderId(), type, text);
            log.info("[SIMULATED EMAIL] {}", text);
        } catch (Exception e) {
            log.error("Failed to process inventory-events message: {}", message, e);
        }
    }
}
