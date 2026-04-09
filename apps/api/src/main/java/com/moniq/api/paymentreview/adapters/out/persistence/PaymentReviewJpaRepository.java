package com.moniq.api.paymentreview.adapters.out.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentReviewJpaRepository extends JpaRepository<PaymentReviewJpaEntity, UUID> {

    Optional<PaymentReviewJpaEntity> findByWorkspaceIdAndSaleId(UUID workspaceId, UUID saleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentReviewJpaEntity p where p.workspaceId = :workspaceId and p.saleId = :saleId")
    Optional<PaymentReviewJpaEntity> findForUpdate(@Param("workspaceId") UUID workspaceId, @Param("saleId") UUID saleId);
}
