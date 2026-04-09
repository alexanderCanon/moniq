package com.moniq.api.paymentreview.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentReview(
        UUID id,
        UUID workspaceId,
        UUID saleId,
        PaymentMethod paymentMethod,
        String evidenceUrl,
        String bankAccountReference,
        BigDecimal submittedAmount,
        LocalDate submittedDate,
        PaymentReviewStatus reviewStatus,
        String reviewNotes,
        UUID reviewedBy,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
