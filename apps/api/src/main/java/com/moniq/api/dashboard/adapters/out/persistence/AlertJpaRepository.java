package com.moniq.api.dashboard.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AlertJpaRepository extends JpaRepository<AlertJpaEntity, UUID> {

    boolean existsByWorkspaceIdAndAlertTypeAndEntityTypeAndEntityIdAndStatus(UUID workspaceId, String alertType, String entityType, UUID entityId, String status);

    List<AlertJpaEntity> findByWorkspaceIdAndAlertTypeAndEntityTypeAndEntityIdAndStatus(UUID workspaceId, String alertType, String entityType, UUID entityId, String status);

    long countByWorkspaceIdAndStatus(UUID workspaceId, String status);
}
