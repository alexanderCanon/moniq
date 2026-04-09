package com.moniq.api.dashboard.adapters.out.persistence;

import com.moniq.api.catalog.adapters.out.persistence.ProductVariantJpaRepository;
import com.moniq.api.customers.adapters.out.persistence.CustomerJpaRepository;
import com.moniq.api.dashboard.application.port.out.DashboardMetricsStore;
import com.moniq.api.sales.adapters.out.persistence.SaleJpaRepository;
import com.moniq.api.sales.domain.SaleStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class DashboardMetricsPersistenceAdapter implements DashboardMetricsStore {

    private final SaleJpaRepository saleJpaRepository;
    private final CustomerJpaRepository customerJpaRepository;
    private final ProductVariantJpaRepository productVariantJpaRepository;

    public DashboardMetricsPersistenceAdapter(
            SaleJpaRepository saleJpaRepository,
            CustomerJpaRepository customerJpaRepository,
            ProductVariantJpaRepository productVariantJpaRepository
    ) {
        this.saleJpaRepository = saleJpaRepository;
        this.customerJpaRepository = customerJpaRepository;
        this.productVariantJpaRepository = productVariantJpaRepository;
    }

    @Override
    public long countSales(UUID workspaceId) {
        return saleJpaRepository.countByWorkspaceId(workspaceId);
    }

    @Override
    public long countPendingSales(UUID workspaceId) {
        return saleJpaRepository.countByWorkspaceIdAndStatus(workspaceId, SaleStatus.PENDING.toDatabaseValue());
    }

    @Override
    public long countCustomers(UUID workspaceId) {
        return customerJpaRepository.countByWorkspaceId(workspaceId);
    }

    @Override
    public long sumStockOnHand(UUID workspaceId) {
        return productVariantJpaRepository.sumStockOnHand(workspaceId);
    }

    @Override
    public BigDecimal sumRevenue(UUID workspaceId) {
        return saleJpaRepository.sumPaidTotal(workspaceId);
    }
}
