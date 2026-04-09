package com.moniq.api.workspace.application;

import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import com.moniq.api.workspace.application.port.out.WorkspaceReader;
import com.moniq.api.workspace.domain.Workspace;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceApplicationService {

    private final WorkspaceReader workspaceReader;
    private final CurrentUserProvider currentUserProvider;

    public WorkspaceApplicationService(WorkspaceReader workspaceReader, CurrentUserProvider currentUserProvider) {
        this.workspaceReader = workspaceReader;
        this.currentUserProvider = currentUserProvider;
    }

    public Workspace getCurrentWorkspace() {
        return workspaceReader.findById(currentUserProvider.getCurrentUser().workspaceId())
                .orElseThrow(() -> Exceptions.notFound("Workspace was not found"));
    }
}
