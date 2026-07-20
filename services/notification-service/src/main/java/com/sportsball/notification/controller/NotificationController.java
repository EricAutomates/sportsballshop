package com.sportsball.notification.controller;

import com.sportsball.notification.dto.NotificationDto;
import com.sportsball.notification.store.NotificationStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationStore notificationStore;

    public NotificationController(NotificationStore notificationStore) {
        this.notificationStore = notificationStore;
    }

    /** Returns the most recent simulated notifications, newest first. Useful for demoing the Kafka fan-out. */
    @GetMapping("/recent")
    public List<NotificationDto> recent(@RequestParam(defaultValue = "50") int limit) {
        return notificationStore.recent(limit);
    }
}
