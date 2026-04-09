package com.moniq.api.audit.adapters.in.web;

import com.moniq.api.audit.application.AuditApplicationService;
import com.moniq.api.audit.domain.AuditLog;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import com.moniq.api.shared.application.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/audit/logs")
@Tag(name = "Audit")
@SecurityRequirement(name = "basicAuth")
public class AuditController {

    private final AuditApplicationService auditApplicationService;

    public AuditController(AuditApplicationService auditApplicationService) {
        this.auditApplicationService = auditApplicationService;
    }

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "List audit logs", description = "Returns the audit trail for sensitive actions in the current workspace.")
    public ApiEnvelope.SuccessResponse<AuditPageResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize
    ) {
        PageResult<AuditLog> result = auditApplicationService.list(page, Math.min(pageSize, 100));
        List<AuditLogResponse> items = result.items().stream()
                .map(log -> new AuditLogResponse(
                        log.id(),
                        log.actorUserId(),
                        log.action(),
                        log.entityType(),
                        log.entityId(),
                        log.beforePayload(),
                        log.afterPayload(),
                        log.createdAt()
                ))
                .toList();

        return ApiEnvelope.success(new AuditPageResponse(
                items,
                result.page(),
                result.pageSize(),
                result.totalItems(),
                result.totalPages()
        ));
    }

    public record AuditPageResponse(
            List<AuditLogResponse> items,
            int page,
            int pageSize,
            long totalItems,
            int totalPages
    ) {
    }

    public record AuditLogResponse(
            UUID id,
            UUID actorUserId,
            String action,
            String entityType,
            UUID entityId,
            String beforePayload,
            String afterPayload,
            Instant createdAt
    ) {
    }
}
