package com.moniq.api.customers.adapters.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, UUID> {

    @Query("""
            select c from CustomerJpaEntity c
            where c.workspaceId = :workspaceId
              and (:search is null or lower(c.fullName) like lower(concat('%', :search, '%'))
                   or lower(c.phone) like lower(concat('%', :search, '%'))
                   or lower(coalesce(c.email, '')) like lower(concat('%', :search, '%')))
            order by c.updatedAt desc
            """)
    Page<CustomerJpaEntity> search(@Param("workspaceId") UUID workspaceId, @Param("search") String search, Pageable pageable);

    Optional<CustomerJpaEntity> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    long countByWorkspaceId(UUID workspaceId);
}
