package com.moniq.api.sales.adapters.out.persistence;

import com.moniq.api.sales.application.port.out.SalesStore;
import com.moniq.api.sales.domain.Sale;
import com.moniq.api.sales.domain.SaleItem;
import com.moniq.api.sales.domain.SaleOrigin;
import com.moniq.api.sales.domain.SaleStatus;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SalesPersistenceAdapter implements SalesStore {

    private final SaleJpaRepository saleJpaRepository;
    private final SaleItemJpaRepository saleItemJpaRepository;

    public SalesPersistenceAdapter(SaleJpaRepository saleJpaRepository, SaleItemJpaRepository saleItemJpaRepository) {
        this.saleJpaRepository = saleJpaRepository;
        this.saleItemJpaRepository = saleItemJpaRepository;
    }

    @Override
    public PageResult<Sale> listByWorkspaceId(UUID workspaceId, String search, SaleStatus status, SaleOrigin origin, Pageable pageable) {
        Page<SaleJpaEntity> page = saleJpaRepository.search(
                workspaceId,
                search,
                status == null ? null : status.toDatabaseValue(),
                origin == null ? null : origin.toDatabaseValue(),
                pageable
        );
        return new PageResult<>(
                page.map(this::toSaleDomain).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public Optional<Sale> findById(UUID workspaceId, UUID saleId) {
        return saleJpaRepository.findByIdAndWorkspaceId(saleId, workspaceId).map(this::toSaleDomain);
    }

    @Override
    public Optional<Sale> findByIdForUpdate(UUID workspaceId, UUID saleId) {
        return saleJpaRepository.findForUpdate(saleId, workspaceId).map(this::toSaleDomain);
    }

    @Override
    public Sale saveSale(Sale sale) {
        SaleJpaEntity entity = new SaleJpaEntity();
        entity.setId(sale.id());
        entity.setWorkspaceId(sale.workspaceId());
        entity.setCustomerId(sale.customerId());
        entity.setStatus(sale.status().toDatabaseValue());
        entity.setOrigin(sale.origin().toDatabaseValue());
        entity.setSubtotal(sale.subtotal());
        entity.setTotal(sale.total());
        entity.setCurrency(sale.currency());
        entity.setCreatedBy(sale.createdBy());
        entity.setCreatedAt(sale.createdAt());
        entity.setUpdatedAt(sale.updatedAt());
        entity.setApprovedAt(sale.approvedAt());
        return toSaleDomain(saleJpaRepository.save(entity));
    }

    @Override
    public List<SaleItem> saveItems(Collection<SaleItem> items) {
        return saleItemJpaRepository.saveAll(items.stream().map(this::toEntity).toList()).stream()
                .map(this::toSaleItemDomain)
                .toList();
    }

    @Override
    public List<SaleItem> findItemsBySaleId(UUID workspaceId, UUID saleId) {
        return saleItemJpaRepository.findByWorkspaceIdAndSaleId(workspaceId, saleId).stream()
                .map(this::toSaleItemDomain)
                .toList();
    }

    private SaleJpaEntity toEntity(Sale sale) {
        SaleJpaEntity entity = new SaleJpaEntity();
        entity.setId(sale.id());
        entity.setWorkspaceId(sale.workspaceId());
        entity.setCustomerId(sale.customerId());
        entity.setStatus(sale.status().toDatabaseValue());
        entity.setOrigin(sale.origin().toDatabaseValue());
        entity.setSubtotal(sale.subtotal());
        entity.setTotal(sale.total());
        entity.setCurrency(sale.currency());
        entity.setCreatedBy(sale.createdBy());
        entity.setCreatedAt(sale.createdAt());
        entity.setUpdatedAt(sale.updatedAt());
        entity.setApprovedAt(sale.approvedAt());
        return entity;
    }

    private SaleItemJpaEntity toEntity(SaleItem saleItem) {
        SaleItemJpaEntity entity = new SaleItemJpaEntity();
        entity.setId(saleItem.id());
        entity.setWorkspaceId(saleItem.workspaceId());
        entity.setSaleId(saleItem.saleId());
        entity.setVariantId(saleItem.variantId());
        entity.setQuantity(saleItem.quantity());
        entity.setUnitPrice(saleItem.unitPrice());
        entity.setLineTotal(saleItem.lineTotal());
        entity.setCreatedAt(saleItem.createdAt());
        return entity;
    }

    private Sale toSaleDomain(SaleJpaEntity entity) {
        return new Sale(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getCustomerId(),
                SaleStatus.fromDatabaseValue(entity.getStatus()),
                SaleOrigin.fromDatabaseValue(entity.getOrigin()),
                entity.getSubtotal(),
                entity.getTotal(),
                entity.getCurrency(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getApprovedAt()
        );
    }

    private SaleItem toSaleItemDomain(SaleItemJpaEntity entity) {
        return new SaleItem(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getSaleId(),
                entity.getVariantId(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getLineTotal(),
                entity.getCreatedAt()
        );
    }
}
