package com.moniq.api.dashboard.adapters.in.web;

import com.moniq.api.dashboard.application.DashboardApplicationService;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Dashboard")
@SecurityRequirement(name = "basicAuth")
public class DashboardController {

    private final DashboardApplicationService dashboardApplicationService;

    public DashboardController(DashboardApplicationService dashboardApplicationService) {
        this.dashboardApplicationService = dashboardApplicationService;
    }

    @GetMapping("/overview/summary")
    @Operation(summary = "Get dashboard summary", description = "Returns the operational dashboard summary for the current workspace.")
    public ApiEnvelope.SuccessResponse<DashboardApplicationService.DashboardSummary> getSummary() {
        return ApiEnvelope.success(dashboardApplicationService.summary());
    }
}
