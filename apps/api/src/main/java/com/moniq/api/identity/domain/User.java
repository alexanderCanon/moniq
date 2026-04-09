package com.moniq.api.identity.domain;

import java.time.Instant;
import java.util.UUID;

public record User(
        UUID id,
        UUID workspaceId,
        String fullName,
        String email,
        String passwordHash,
        UserRole role,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
