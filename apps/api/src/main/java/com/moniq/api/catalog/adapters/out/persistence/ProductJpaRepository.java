package com.moniq.api.catalog.adapters.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, UUID> {

    @Query("""
            select p from ProductJpaEntity p
            where p.workspaceId = :workspaceId
              and (:search is null or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.baseSku) like lower(concat('%', :search, '%')))
              and (:active is null or p.active = :active)
            order by p.updatedAt desc
            """)
    Page<ProductJpaEntity> search(
            @Param("workspaceId") UUID workspaceId,
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );

    Optional<ProductJpaEntity> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    boolean existsByWorkspaceIdAndBaseSkuIgnoreCase(UUID workspaceId, String baseSku);
}
