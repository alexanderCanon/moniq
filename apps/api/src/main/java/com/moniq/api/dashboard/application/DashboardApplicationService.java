package com.moniq.api.dashboard.application;

import com.moniq.api.dashboard.application.port.out.AlertStore;
import com.moniq.api.dashboard.application.port.out.DashboardMetricsStore;
import com.moniq.api.shared.application.CurrentUserProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DashboardApplicationService {

    private final DashboardMetricsStore dashboardMetricsStore;
    private final AlertStore alertStore;
    private final CurrentUserProvider currentUserProvider;

    public DashboardApplicationService(
            DashboardMetricsStore dashboardMetricsStore,
            AlertStore alertStore,
            CurrentUserProvider currentUserProvider
    ) {
        this.dashboardMetricsStore = dashboardMetricsStore;
        this.alertStore = alertStore;
        this.currentUserProvider = currentUserProvider;
    }

    public DashboardSummary summary() {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        long openAlerts = alertStore.countOpenAlerts(workspaceId);
        long sales = dashboardMetricsStore.countSales(workspaceId);
        long pendingSales = dashboardMetricsStore.countPendingSales(workspaceId);
        long customers = dashboardMetricsStore.countCustomers(workspaceId);
        long stockUnits = dashboardMetricsStore.sumStockOnHand(workspaceId);
        BigDecimal revenue = dashboardMetricsStore.sumRevenue(workspaceId);

        return new DashboardSummary(
                workspaceId,
                Instant.now(),
                openAlerts,
                List.of(
                        new SummaryCard("sales", "Sales", BigDecimal.valueOf(sales), null),
                        new SummaryCard("pending_sales", "Pending Sales", BigDecimal.valueOf(pendingSales), null),
                        new SummaryCard("customers", "Customers", BigDecimal.valueOf(customers), null),
                        new SummaryCard("stock", "Stock Units", BigDecimal.valueOf(stockUnits), null),
                        new SummaryCard("alerts", "Alerts", BigDecimal.valueOf(openAlerts), null),
                        new SummaryCard("revenue", "Revenue", revenue, null)
                )
        );
    }

    public record DashboardSummary(
            UUID workspaceId,
            Instant generatedAt,
            long openAlerts,
            List<SummaryCard> cards
    ) {
    }

    public record SummaryCard(
            String key,
            String label,
            BigDecimal value,
            Double deltaPct
    ) {
    }
}
