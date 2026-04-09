package com.moniq.api.paymentreview.domain;

public enum PaymentReviewStatus {
    PENDING_REVIEW,
    APPROVED,
    REJECTED;

    public String toDatabaseValue() {
        return name().toLowerCase();
    }

    public static PaymentReviewStatus fromDatabaseValue(String value) {
        return PaymentReviewStatus.valueOf(value.toUpperCase());
    }
}
