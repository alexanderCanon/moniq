package com.moniq.api.catalog.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ProductVariant(
        UUID id,
        UUID workspaceId,
        UUID productId,
        String sku,
        Map<String, String> attributes,
        BigDecimal price,
        BigDecimal cost,
        int stockOnHand,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
