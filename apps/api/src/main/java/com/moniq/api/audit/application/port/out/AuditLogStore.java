package com.moniq.api.audit.application.port.out;

import com.moniq.api.audit.domain.AuditLog;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AuditLogStore {

    void record(
            UUID workspaceId,
            UUID actorUserId,
            String action,
            String entityType,
            UUID entityId,
            String beforePayload,
            String afterPayload
    );

    PageResult<AuditLog> listByWorkspaceId(UUID workspaceId, Pageable pageable);
}
