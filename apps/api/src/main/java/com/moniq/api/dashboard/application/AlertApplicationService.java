package com.moniq.api.dashboard.application;

import com.moniq.api.dashboard.application.port.out.AlertStore;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AlertApplicationService {

    public static final String PENDING_PAYMENT_REVIEW_ALERT = "pending_payment_review";

    private final AlertStore alertStore;

    public AlertApplicationService(AlertStore alertStore) {
        this.alertStore = alertStore;
    }

    public void markPendingPaymentReview(UUID workspaceId, UUID saleId) {
        alertStore.createIfMissing(
                workspaceId,
                PENDING_PAYMENT_REVIEW_ALERT,
                "sale",
                saleId,
                "Sale has a payment review pending manual validation"
        );
    }

    public void resolvePendingPaymentReview(UUID workspaceId, UUID saleId) {
        alertStore.resolveByEntity(workspaceId, PENDING_PAYMENT_REVIEW_ALERT, "sale", saleId);
    }
}
