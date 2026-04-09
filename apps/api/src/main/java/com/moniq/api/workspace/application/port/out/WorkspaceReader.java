package com.moniq.api.workspace.application.port.out;

import com.moniq.api.workspace.domain.Workspace;

import java.util.Optional;
import java.util.UUID;

public interface WorkspaceReader {

    Optional<Workspace> findById(UUID workspaceId);
}
