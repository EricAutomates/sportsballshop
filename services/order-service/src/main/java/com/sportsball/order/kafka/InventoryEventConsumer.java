package com.sportsball.order.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportsball.order.events.InventoryUpdatedEvent;
import com.sportsball.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    public InventoryEventConsumer(ObjectMapper objectMapper, OrderService orderService) {
        this.objectMapper = objectMapper;
        this.orderService = orderService;
    }

    @KafkaListener(topics = "${topics.inventory-events}", groupId = "order-service-group")
    public void onInventoryUpdated(String message) {
        try {
            InventoryUpdatedEvent event = objectMapper.readValue(message, InventoryUpdatedEvent.class);
            log.info("Received InventoryUpdatedEvent orderId={} status={}", event.orderId(), event.status());
            orderService.applyInventoryDecision(event);
        } catch (Exception e) {
            log.error("Failed to process inventory-events message: {}", message, e);
        }
    }
}
