package com.moniq.api.workspace.domain;

import java.time.Instant;
import java.util.UUID;

public record Workspace(
        UUID id,
        String name,
        String category,
        String timezone,
        String currency,
        String locale,
        Instant createdAt,
        Instant updatedAt
) {
}
