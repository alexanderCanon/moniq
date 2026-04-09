package com.moniq.api.sales.adapters.out.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface SaleJpaRepository extends JpaRepository<SaleJpaEntity, UUID> {

    @Query("""
            select s from SaleJpaEntity s
            left join com.moniq.api.customers.adapters.out.persistence.CustomerJpaEntity c on c.id = s.customerId
            where s.workspaceId = :workspaceId
              and (:status is null or s.status = :status)
              and (:origin is null or s.origin = :origin)
              and (:search is null or lower(c.fullName) like lower(concat('%', :search, '%'))
                   or lower(coalesce(c.phone, '')) like lower(concat('%', :search, '%'))
                   or str(s.id) like concat('%', :search, '%'))
            order by s.createdAt desc
            """)
    Page<SaleJpaEntity> search(
            @Param("workspaceId") UUID workspaceId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("origin") String origin,
            Pageable pageable
    );

    Optional<SaleJpaEntity> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SaleJpaEntity s where s.id = :id and s.workspaceId = :workspaceId")
    Optional<SaleJpaEntity> findForUpdate(@Param("id") UUID id, @Param("workspaceId") UUID workspaceId);

    long countByWorkspaceId(UUID workspaceId);

    long countByWorkspaceIdAndStatus(UUID workspaceId, String status);

    @Query("select coalesce(sum(s.total), 0) from SaleJpaEntity s where s.workspaceId = :workspaceId and s.status = 'paid'")
    BigDecimal sumPaidTotal(@Param("workspaceId") UUID workspaceId);
}
