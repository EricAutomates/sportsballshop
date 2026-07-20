package com.sportsball.order.service;

import com.sportsball.order.client.ProductClient;
import com.sportsball.order.client.ProductDto;
import com.sportsball.order.dto.OrderItemRequest;
import com.sportsball.order.dto.OrderRequest;
import com.sportsball.order.dto.OrderResponse;
import com.sportsball.order.events.InventoryUpdatedEvent;
import com.sportsball.order.events.OrderCreatedEvent;
import com.sportsball.order.events.OrderItemEvent;
import com.sportsball.order.exception.ResourceNotFoundException;
import com.sportsball.order.kafka.OrderEventProducer;
import com.sportsball.order.model.Order;
import com.sportsball.order.model.OrderItem;
import com.sportsball.order.model.OrderStatus;
import com.sportsball.order.repository.OrderRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderEventProducer orderEventProducer;

    private final Counter ordersCreatedCounter;
    private final Counter ordersConfirmedCounter;
    private final Counter ordersRejectedCounter;

    public OrderService(OrderRepository orderRepository,
                         ProductClient productClient,
                         OrderEventProducer orderEventProducer,
                         MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.orderEventProducer = orderEventProducer;
        this.ordersCreatedCounter = meterRegistry.counter("orders.created");
        this.ordersConfirmedCounter = meterRegistry.counter("orders.confirmed");
        this.ordersRejectedCounter = meterRegistry.counter("orders.rejected");
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName());
        order.setCustomerEmail(request.customerEmail());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.items()) {
            // Synchronous REST call to product-service: validates the product
            // exists and snapshots its current price at order time.
            ProductDto product = productClient.getProduct(itemRequest.productId());
            OrderItem item = new OrderItem(product.id(), product.name(), itemRequest.quantity(), product.price());
            order.addItem(item);
            total = total.add(item.getSubtotal());
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        ordersCreatedCounter.increment();
        log.info("Created order id={} status=PENDING total={}", saved.getId(), saved.getTotalAmount());

        List<OrderItemEvent> eventItems = saved.getItems().stream()
                .map(i -> new OrderItemEvent(i.getProductId(), i.getQuantity()))
                .toList();
        orderEventProducer.publish(new OrderCreatedEvent(
                saved.getId(), saved.getCustomerName(), saved.getCustomerEmail(), eventItems
        ));

        return OrderResponse.fromEntity(saved);
    }

    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        return OrderResponse.fromEntity(order);
    }

    public List<OrderResponse> getOrders(String customerEmail) {
        List<Order> orders = (customerEmail == null || customerEmail.isBlank())
                ? orderRepository.findAll()
                : orderRepository.findByCustomerEmailIgnoreCase(customerEmail);
        return orders.stream().map(OrderResponse::fromEntity).toList();
    }

    /**
     * Invoked by the Kafka listener when inventory-service reports whether
     * an order's items could be reserved. Idempotent-ish: if the order is
     * already past PENDING, the update is ignored (protects against
     * duplicate delivery, which Kafka's at-least-once semantics allow).
     */
    @Transactional
    public void applyInventoryDecision(InventoryUpdatedEvent event) {
        Order order = orderRepository.findById(event.orderId()).orElse(null);
        if (order == null) {
            log.warn("Received inventory decision for unknown orderId={}", event.orderId());
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Ignoring duplicate inventory decision for orderId={} (already {})",
                    event.orderId(), order.getStatus());
            return;
        }

        if ("CONFIRMED".equalsIgnoreCase(event.status())) {
            order.setStatus(OrderStatus.CONFIRMED);
            ordersConfirmedCounter.increment();
        } else {
            order.setStatus(OrderStatus.OUT_OF_STOCK);
            ordersRejectedCounter.increment();
        }
        orderRepository.save(order);
        log.info("Order id={} updated to status={} reason={}", order.getId(), order.getStatus(), event.reason());
    }
}
