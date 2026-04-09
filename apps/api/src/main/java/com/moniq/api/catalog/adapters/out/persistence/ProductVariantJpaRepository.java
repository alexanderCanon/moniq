package com.moniq.api.catalog.adapters.out.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductVariantJpaRepository extends JpaRepository<ProductVariantJpaEntity, UUID> {

    Page<ProductVariantJpaEntity> findByWorkspaceIdAndProductIdOrderByUpdatedAtDesc(UUID workspaceId, UUID productId, Pageable pageable);

    Optional<ProductVariantJpaEntity> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ProductVariantJpaEntity v where v.id = :id and v.workspaceId = :workspaceId")
    Optional<ProductVariantJpaEntity> findForUpdate(@Param("id") UUID id, @Param("workspaceId") UUID workspaceId);

    List<ProductVariantJpaEntity> findByWorkspaceIdAndIdIn(UUID workspaceId, Collection<UUID> ids);

    boolean existsByWorkspaceIdAndSkuIgnoreCase(UUID workspaceId, String sku);

    @Query("select coalesce(sum(v.stockOnHand), 0) from ProductVariantJpaEntity v where v.workspaceId = :workspaceId")
    long sumStockOnHand(@Param("workspaceId") UUID workspaceId);
}
