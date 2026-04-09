package com.moniq.api.paymentreview.adapters.out.persistence;

import com.moniq.api.paymentreview.application.port.out.PaymentReviewStore;
import com.moniq.api.paymentreview.domain.PaymentMethod;
import com.moniq.api.paymentreview.domain.PaymentReview;
import com.moniq.api.paymentreview.domain.PaymentReviewStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentReviewPersistenceAdapter implements PaymentReviewStore {

    private final PaymentReviewJpaRepository paymentReviewJpaRepository;

    public PaymentReviewPersistenceAdapter(PaymentReviewJpaRepository paymentReviewJpaRepository) {
        this.paymentReviewJpaRepository = paymentReviewJpaRepository;
    }

    @Override
    public Optional<PaymentReview> findBySaleId(UUID workspaceId, UUID saleId) {
        return paymentReviewJpaRepository.findByWorkspaceIdAndSaleId(workspaceId, saleId).map(this::toDomain);
    }

    @Override
    public Optional<PaymentReview> findBySaleIdForUpdate(UUID workspaceId, UUID saleId) {
        return paymentReviewJpaRepository.findForUpdate(workspaceId, saleId).map(this::toDomain);
    }

    @Override
    public PaymentReview save(PaymentReview paymentReview) {
        PaymentReviewJpaEntity entity = new PaymentReviewJpaEntity();
        entity.setId(paymentReview.id());
        entity.setWorkspaceId(paymentReview.workspaceId());
        entity.setSaleId(paymentReview.saleId());
        entity.setPaymentMethod(paymentReview.paymentMethod().toDatabaseValue());
        entity.setEvidenceUrl(paymentReview.evidenceUrl());
        entity.setBankAccountReference(paymentReview.bankAccountReference());
        entity.setSubmittedAmount(paymentReview.submittedAmount());
        entity.setSubmittedDate(paymentReview.submittedDate());
        entity.setReviewStatus(paymentReview.reviewStatus().toDatabaseValue());
        entity.setReviewNotes(paymentReview.reviewNotes());
        entity.setReviewedBy(paymentReview.reviewedBy());
        entity.setReviewedAt(paymentReview.reviewedAt());
        entity.setCreatedAt(paymentReview.createdAt());
        entity.setUpdatedAt(paymentReview.updatedAt());
        return toDomain(paymentReviewJpaRepository.save(entity));
    }

    private PaymentReview toDomain(PaymentReviewJpaEntity entity) {
        return new PaymentReview(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getSaleId(),
                PaymentMethod.fromDatabaseValue(entity.getPaymentMethod()),
                entity.getEvidenceUrl(),
                entity.getBankAccountReference(),
                entity.getSubmittedAmount(),
                entity.getSubmittedDate(),
                PaymentReviewStatus.fromDatabaseValue(entity.getReviewStatus()),
                entity.getReviewNotes(),
                entity.getReviewedBy(),
                entity.getReviewedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
