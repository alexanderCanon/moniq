package com.moniq.api.inventory.domain;

import java.time.Instant;
import java.util.UUID;

public record InventoryMovement(
        UUID id,
        UUID workspaceId,
        UUID variantId,
        InventoryMovementType movementType,
        int quantity,
        String reason,
        String referenceType,
        UUID referenceId,
        UUID createdBy,
        Instant createdAt
) {
}
