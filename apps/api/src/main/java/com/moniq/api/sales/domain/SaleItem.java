package com.moniq.api.sales.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SaleItem(
        UUID id,
        UUID workspaceId,
        UUID saleId,
        UUID variantId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        Instant createdAt
) {
}
