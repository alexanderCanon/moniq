package com.moniq.api.customers.domain;

import java.time.Instant;
import java.util.UUID;

public record Customer(
        UUID id,
        UUID workspaceId,
        String fullName,
        String email,
        String phone,
        String address,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
