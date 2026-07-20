package com.sportsball.inventory.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportsball.inventory.events.OrderCreatedEvent;
import com.sportsball.inventory.events.OrderItemEvent;
import com.sportsball.inventory.events.InventoryUpdatedEvent;
import com.sportsball.inventory.model.Inventory;
import com.sportsball.inventory.repository.InventoryRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Consumes OrderCreatedEvent from "order-events" and decides, atomically,
 * whether every line item in the order can be reserved from stock.
 * The decision (CONFIRMED or OUT_OF_STOCK) is published to
 * "inventory-events" for order-service and notification-service to react to.
 *
 * This is an all-or-nothing reservation: if any single item is unavailable
 * (or unknown to inventory-service), no stock is decremented for the order.
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final InventoryRepository inventoryRepository;
    private final InventoryEventProducer inventoryEventProducer;

    public OrderEventConsumer(ObjectMapper objectMapper,
                               InventoryRepository inventoryRepository,
                               InventoryEventProducer inventoryEventProducer) {
        this.objectMapper = objectMapper;
        this.inventoryRepository = inventoryRepository;
        this.inventoryEventProducer = inventoryEventProducer;
    }

    @KafkaListener(topics = "${topics.order-events}", groupId = "inventory-service-group")
    public void onOrderCreated(String message) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
            log.info("Received OrderCreatedEvent orderId={} itemCount={}", event.orderId(), event.items().size());
            reserveStock(event);
        } catch (Exception e) {
            log.error("Failed to process order-events message: {}", message, e);
        }
    }

    @Transactional
    void reserveStock(OrderCreatedEvent event) {
        Map<Long, Inventory> touched = new HashMap<>();
        String outOfStockReason = null;

        for (OrderItemEvent item : event.items()) {
            Inventory inventory = inventoryRepository.findById(item.productId()).orElse(null);
            if (inventory == null) {
                outOfStockReason = "Unknown product id " + item.productId();
                break;
            }
            if (inventory.getQuantityAvailable() < item.quantity()) {
                outOfStockReason = "Insufficient stock for " + inventory.getProductName()
                        + " (requested " + item.quantity() + ", available " + inventory.getQuantityAvailable() + ")";
                break;
            }
            touched.put(item.productId(), inventory);
        }

        if (outOfStockReason != null) {
            log.warn("Order {} could not be fulfilled: {}", event.orderId(), outOfStockReason);
            inventoryEventProducer.publish(new InventoryUpdatedEvent(event.orderId(), "OUT_OF_STOCK", outOfStockReason));
            return;
        }

        for (OrderItemEvent item : event.items()) {
            Inventory inventory = touched.get(item.productId());
            inventory.setQuantityAvailable(inventory.getQuantityAvailable() - item.quantity());
        }
        inventoryRepository.saveAll(touched.values());

        log.info("Order {} confirmed - stock reserved", event.orderId());
        inventoryEventProducer.publish(new InventoryUpdatedEvent(event.orderId(), "CONFIRMED", "Stock reserved"));
    }
}
