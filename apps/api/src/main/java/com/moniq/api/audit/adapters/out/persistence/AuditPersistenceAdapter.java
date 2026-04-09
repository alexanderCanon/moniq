package com.moniq.api.audit.adapters.out.persistence;

import com.moniq.api.audit.application.port.out.AuditLogStore;
import com.moniq.api.audit.domain.AuditLog;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditPersistenceAdapter implements AuditLogStore {

    private final AuditLogJpaRepository auditLogJpaRepository;

    public AuditPersistenceAdapter(AuditLogJpaRepository auditLogJpaRepository) {
        this.auditLogJpaRepository = auditLogJpaRepository;
    }

    @Override
    public void record(
            UUID workspaceId,
            UUID actorUserId,
            String action,
            String entityType,
            UUID entityId,
            String beforePayload,
            String afterPayload
    ) {
        AuditLogJpaEntity entity = new AuditLogJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setWorkspaceId(workspaceId);
        entity.setActorUserId(actorUserId);
        entity.setAction(action);
        entity.setEntityType(entityType);
        entity.setEntityId(entityId);
        entity.setBeforePayload(beforePayload);
        entity.setAfterPayload(afterPayload);
        auditLogJpaRepository.save(entity);
    }

    @Override
    public PageResult<AuditLog> listByWorkspaceId(UUID workspaceId, Pageable pageable) {
        Page<AuditLogJpaEntity> page = auditLogJpaRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId, pageable);
        return new PageResult<>(
                page.map(this::toDomain).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    private AuditLog toDomain(AuditLogJpaEntity entity) {
        return new AuditLog(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getActorUserId(),
                entity.getAction(),
                entity.getEntityType(),
                entity.getEntityId(),
                entity.getBeforePayload(),
                entity.getAfterPayload(),
                entity.getCreatedAt()
        );
    }
}
