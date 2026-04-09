package com.moniq.api.dashboard.application.port.out;

import java.util.UUID;

public interface AlertStore {

    void createIfMissing(UUID workspaceId, String alertType, String entityType, UUID entityId, String message);

    void resolveByEntity(UUID workspaceId, String alertType, String entityType, UUID entityId);

    long countOpenAlerts(UUID workspaceId);
}
