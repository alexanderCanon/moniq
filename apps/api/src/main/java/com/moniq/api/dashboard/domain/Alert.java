package com.moniq.api.dashboard.domain;

import java.time.Instant;
import java.util.UUID;

public record Alert(
        UUID id,
        UUID workspaceId,
        String alertType,
        String entityType,
        UUID entityId,
        String status,
        String message,
        Instant createdAt,
        Instant resolvedAt
) {
}
