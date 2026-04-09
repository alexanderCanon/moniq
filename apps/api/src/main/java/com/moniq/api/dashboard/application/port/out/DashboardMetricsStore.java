package com.moniq.api.dashboard.application.port.out;

import java.math.BigDecimal;
import java.util.UUID;

public interface DashboardMetricsStore {

    long countSales(UUID workspaceId);

    long countPendingSales(UUID workspaceId);

    long countCustomers(UUID workspaceId);

    long sumStockOnHand(UUID workspaceId);

    BigDecimal sumRevenue(UUID workspaceId);
}
