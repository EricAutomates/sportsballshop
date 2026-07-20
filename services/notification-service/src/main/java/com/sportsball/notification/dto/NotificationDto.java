package com.sportsball.notification.dto;

import java.time.Instant;

public record NotificationDto(
        String id,
        Long orderId,
        String type,
        String message,
        Instant timestamp
) {
}
