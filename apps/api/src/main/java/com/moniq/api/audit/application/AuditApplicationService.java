package com.moniq.api.audit.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moniq.api.audit.application.port.out.AuditLogStore;
import com.moniq.api.audit.domain.AuditLog;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditApplicationService {

    private final AuditLogStore auditLogStore;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;

    public AuditApplicationService(
            AuditLogStore auditLogStore,
            CurrentUserProvider currentUserProvider,
            ObjectMapper objectMapper
    ) {
        this.auditLogStore = auditLogStore;
        this.currentUserProvider = currentUserProvider;
        this.objectMapper = objectMapper;
    }

    public void record(String action, String entityType, UUID entityId, Object beforePayload, Object afterPayload) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        auditLogStore.record(
                currentUser.workspaceId(),
                currentUser.userId(),
                action,
                entityType,
                entityId,
                serialize(beforePayload),
                serialize(afterPayload)
        );
    }

    public PageResult<AuditLog> list(int page, int pageSize) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        return auditLogStore.listByWorkspaceId(currentUser.workspaceId(), PageRequest.of(page, pageSize));
    }

    private String serialize(Object payload) {
        if (payload == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize audit payload", exception);
        }
    }
}
