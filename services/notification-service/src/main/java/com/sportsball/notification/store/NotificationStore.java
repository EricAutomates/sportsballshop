package com.sportsball.notification.store;

import com.sportsball.notification.dto.NotificationDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * notification-service has no database of its own by design -- it exists
 * purely to react to events and "send" (simulate + log) notifications.
 * This bounded in-memory deque exists only so the /api/notifications/recent
 * endpoint has something to show for demo/testing purposes; it is not a
 * durable store and resets whenever the container restarts.
 */
@Component
public class NotificationStore {

    private final Deque<NotificationDto> notifications = new ConcurrentLinkedDeque<>();
    private final int maxInMemory;

    public NotificationStore(@Value("${notifications.max-in-memory:200}") int maxInMemory) {
        this.maxInMemory = maxInMemory;
    }

    public void add(Long orderId, String type, String message) {
        notifications.addFirst(new NotificationDto(
                UUID.randomUUID().toString(), orderId, type, message, Instant.now()
        ));
        while (notifications.size() > maxInMemory) {
            notifications.removeLast();
        }
    }

    public List<NotificationDto> recent(int limit) {
        List<NotificationDto> snapshot = new ArrayList<>(notifications);
        if (limit > 0 && limit < snapshot.size()) {
            return Collections.unmodifiableList(snapshot.subList(0, limit));
        }
        return Collections.unmodifiableList(snapshot);
    }
}
