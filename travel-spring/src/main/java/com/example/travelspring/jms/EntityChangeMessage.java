package com.example.travelspring.jms;

import java.time.OffsetDateTime;

public record EntityChangeMessage(
        String operation,
        String entityType,
        Integer entityId,
        String oldValues,
        String newValues,
        OffsetDateTime createdAt
) {
}