package com.moniq.api.paymentreview.application.port.out;

import com.moniq.api.paymentreview.domain.PaymentReview;

import java.util.Optional;
import java.util.UUID;

public interface PaymentReviewStore {

    Optional<PaymentReview> findBySaleId(UUID workspaceId, UUID saleId);

    Optional<PaymentReview> findBySaleIdForUpdate(UUID workspaceId, UUID saleId);

    PaymentReview save(PaymentReview paymentReview);
}
