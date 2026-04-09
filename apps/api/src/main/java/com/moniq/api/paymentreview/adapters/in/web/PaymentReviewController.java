package com.moniq.api.paymentreview.adapters.in.web;

import com.moniq.api.paymentreview.application.PaymentReviewApplicationService;
import com.moniq.api.paymentreview.domain.PaymentMethod;
import com.moniq.api.paymentreview.domain.PaymentReview;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Validated
@RestController
@Tag(name = "Payment Review")
@SecurityRequirement(name = "basicAuth")
public class PaymentReviewController {

    private final PaymentReviewApplicationService paymentReviewApplicationService;

    public PaymentReviewController(PaymentReviewApplicationService paymentReviewApplicationService) {
        this.paymentReviewApplicationService = paymentReviewApplicationService;
    }

    @GetMapping("/sales/{saleId}/payment-review")
    @Operation(summary = "Get payment review", description = "Returns the payment review for a sale in the current workspace.")
    public ApiEnvelope.SuccessResponse<PaymentReviewResponse> getBySaleId(@PathVariable UUID saleId) {
        return ApiEnvelope.success(toResponse(paymentReviewApplicationService.getBySaleId(saleId)));
    }

    @PostMapping("/sales/{saleId}/payment-review")
    @Operation(summary = "Register payment review", description = "Creates or updates the manual payment review for a pending sale.")
    public ApiEnvelope.SuccessResponse<PaymentReviewResponse> register(
            @PathVariable UUID saleId,
            @Valid @RequestBody RegisterPaymentReviewRequest request
    ) {
        PaymentReview paymentReview = paymentReviewApplicationService.register(saleId, new PaymentReviewApplicationService.RegisterPaymentReviewCommand(
                PaymentMethod.valueOf(request.paymentMethod().toUpperCase()),
                request.evidenceUrl(),
                request.bankAccountReference(),
                request.submittedAmount(),
                request.submittedDate(),
                request.notes()
        ));
        return ApiEnvelope.success(toResponse(paymentReview));
    }

    @PostMapping("/sales/{saleId}/approve-payment")
    @Operation(summary = "Approve payment", description = "Approves the payment review, updates the sale to paid and deducts inventory atomically.")
    public ApiEnvelope.SuccessResponse<PaymentReviewResponse> approve(@PathVariable UUID saleId) {
        return ApiEnvelope.success(toResponse(paymentReviewApplicationService.approvePayment(saleId)));
    }

    @PostMapping("/sales/{saleId}/reject-payment")
    @Operation(summary = "Reject payment", description = "Rejects the payment review without affecting inventory.")
    public ApiEnvelope.SuccessResponse<PaymentReviewResponse> reject(
            @PathVariable UUID saleId,
            @Valid @RequestBody RejectPaymentRequest request
    ) {
        return ApiEnvelope.success(toResponse(paymentReviewApplicationService.rejectPayment(
                saleId,
                new PaymentReviewApplicationService.RejectPaymentCommand(request.notes())
        )));
    }

    private static PaymentReviewResponse toResponse(PaymentReview paymentReview) {
        return new PaymentReviewResponse(
                paymentReview.id(),
                paymentReview.saleId(),
                paymentReview.paymentMethod().toDatabaseValue(),
                paymentReview.evidenceUrl(),
                paymentReview.bankAccountReference(),
                paymentReview.submittedAmount(),
                paymentReview.submittedDate(),
                paymentReview.reviewStatus().toDatabaseValue(),
                paymentReview.reviewedBy(),
                paymentReview.reviewedAt(),
                paymentReview.reviewNotes(),
                paymentReview.createdAt(),
                paymentReview.updatedAt()
        );
    }

    public record RegisterPaymentReviewRequest(
            @NotBlank @Size(max = 30) String paymentMethod,
            @Size(max = 500) String evidenceUrl,
            @Size(max = 120) String bankAccountReference,
            @NotNull BigDecimal submittedAmount,
            @NotNull LocalDate submittedDate,
            @Size(max = 500) String notes
    ) {
    }

    public record RejectPaymentRequest(@NotBlank @Size(max = 500) String notes) {
    }

    public record PaymentReviewResponse(
            UUID id,
            UUID saleId,
            String paymentMethod,
            String evidenceUrl,
            String bankAccountReference,
            BigDecimal submittedAmount,
            LocalDate submittedDate,
            String reviewStatus,
            UUID reviewedBy,
            Instant reviewedAt,
            String notes,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
