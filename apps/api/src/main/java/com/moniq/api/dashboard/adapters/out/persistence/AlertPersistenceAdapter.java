package com.moniq.api.dashboard.adapters.out.persistence;

import com.moniq.api.dashboard.application.port.out.AlertStore;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class AlertPersistenceAdapter implements AlertStore {

    private static final String OPEN_STATUS = "open";
    private static final String RESOLVED_STATUS = "resolved";

    private final AlertJpaRepository alertJpaRepository;

    public AlertPersistenceAdapter(AlertJpaRepository alertJpaRepository) {
        this.alertJpaRepository = alertJpaRepository;
    }

    @Override
    public void createIfMissing(UUID workspaceId, String alertType, String entityType, UUID entityId, String message) {
        boolean exists = alertJpaRepository.existsByWorkspaceIdAndAlertTypeAndEntityTypeAndEntityIdAndStatus(
                workspaceId,
                alertType,
                entityType,
                entityId,
                OPEN_STATUS
        );
        if (exists) {
            return;
        }

        AlertJpaEntity entity = new AlertJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setWorkspaceId(workspaceId);
        entity.setAlertType(alertType);
        entity.setEntityType(entityType);
        entity.setEntityId(entityId);
        entity.setStatus(OPEN_STATUS);
        entity.setMessage(message);
        alertJpaRepository.save(entity);
    }

    @Override
    public void resolveByEntity(UUID workspaceId, String alertType, String entityType, UUID entityId) {
        alertJpaRepository.findByWorkspaceIdAndAlertTypeAndEntityTypeAndEntityIdAndStatus(
                        workspaceId,
                        alertType,
                        entityType,
                        entityId,
                        OPEN_STATUS
                )
                .forEach(alert -> {
                    alert.setStatus(RESOLVED_STATUS);
                    alert.setResolvedAt(Instant.now());
                    alertJpaRepository.save(alert);
                });
    }

    @Override
    public long countOpenAlerts(UUID workspaceId) {
        return alertJpaRepository.countByWorkspaceIdAndStatus(workspaceId, OPEN_STATUS);
    }
}
