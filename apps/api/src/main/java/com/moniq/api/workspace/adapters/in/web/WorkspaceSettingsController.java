package com.moniq.api.workspace.adapters.in.web;

import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import com.moniq.api.workspace.application.WorkspaceApplicationService;
import com.moniq.api.workspace.domain.Workspace;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@Tag(name = "Workspace")
@SecurityRequirement(name = "basicAuth")
public class WorkspaceSettingsController {

    private final WorkspaceApplicationService workspaceApplicationService;

    public WorkspaceSettingsController(WorkspaceApplicationService workspaceApplicationService) {
        this.workspaceApplicationService = workspaceApplicationService;
    }

    @GetMapping("/settings/profile")
    @Operation(summary = "Get workspace profile", description = "Returns the basic workspace configuration for the authenticated user.")
    public ApiEnvelope.SuccessResponse<WorkspaceProfileResponse> getWorkspaceProfile() {
        Workspace workspace = workspaceApplicationService.getCurrentWorkspace();
        return ApiEnvelope.success(new WorkspaceProfileResponse(
                workspace.id(),
                workspace.name(),
                workspace.category(),
                workspace.timezone(),
                workspace.currency(),
                workspace.locale(),
                workspace.createdAt()
        ));
    }

    public record WorkspaceProfileResponse(
            UUID id,
            String name,
            String category,
            String timezone,
            String currency,
            String locale,
            Instant createdAt
    ) {
    }
}
