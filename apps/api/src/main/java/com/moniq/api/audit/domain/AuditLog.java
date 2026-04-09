package com.moniq.api.audit.domain;

import java.time.Instant;
import java.util.UUID;

public record AuditLog(
        UUID id,
        UUID workspaceId,
        UUID actorUserId,
        String action,
        String entityType,
        UUID entityId,
        String beforePayload,
        String afterPayload,
        Instant createdAt
) {
}
