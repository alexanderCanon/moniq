package com.moniq.api.catalog.domain;

import java.time.Instant;
import java.util.UUID;

public record Product(
        UUID id,
        UUID workspaceId,
        String name,
        String description,
        String baseSku,
        String category,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
