package com.moniq.api.sales.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Sale(
        UUID id,
        UUID workspaceId,
        UUID customerId,
        SaleStatus status,
        SaleOrigin origin,
        BigDecimal subtotal,
        BigDecimal total,
        String currency,
        UUID createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant approvedAt
) {
}
