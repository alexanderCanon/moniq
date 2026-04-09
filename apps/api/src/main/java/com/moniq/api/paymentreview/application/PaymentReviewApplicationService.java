package com.moniq.api.paymentreview.application;

import com.moniq.api.audit.application.AuditApplicationService;
import com.moniq.api.dashboard.application.AlertApplicationService;
import com.moniq.api.inventory.application.InventoryApplicationService;
import com.moniq.api.paymentreview.application.port.out.PaymentReviewStore;
import com.moniq.api.paymentreview.domain.PaymentMethod;
import com.moniq.api.paymentreview.domain.PaymentReview;
import com.moniq.api.paymentreview.domain.PaymentReviewStatus;
import com.moniq.api.sales.application.SalesApplicationService;
import com.moniq.api.sales.domain.Sale;
import com.moniq.api.sales.domain.SaleItem;
import com.moniq.api.sales.domain.SaleStatus;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentReviewApplicationService {

    private final PaymentReviewStore paymentReviewStore;
    private final SalesApplicationService salesApplicationService;
    private final InventoryApplicationService inventoryApplicationService;
    private final CurrentUserProvider currentUserProvider;
    private final AuditApplicationService auditApplicationService;
    private final AlertApplicationService alertApplicationService;

    public PaymentReviewApplicationService(
            PaymentReviewStore paymentReviewStore,
            SalesApplicationService salesApplicationService,
            InventoryApplicationService inventoryApplicationService,
            CurrentUserProvider currentUserProvider,
            AuditApplicationService auditApplicationService,
            AlertApplicationService alertApplicationService
    ) {
        this.paymentReviewStore = paymentReviewStore;
        this.salesApplicationService = salesApplicationService;
        this.inventoryApplicationService = inventoryApplicationService;
        this.currentUserProvider = currentUserProvider;
        this.auditApplicationService = auditApplicationService;
        this.alertApplicationService = alertApplicationService;
    }

    @Transactional
    public PaymentReview register(UUID saleId, RegisterPaymentReviewCommand command) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        Sale sale = salesApplicationService.getForUpdate(currentUser.workspaceId(), saleId);
        validateReviewPayload(command.paymentMethod(), command.evidenceUrl(), command.bankAccountReference(), command.submittedAmount(), command.submittedDate());
        if (sale.status() != SaleStatus.PENDING) {
            throw Exceptions.conflict("Payment review can only be registered for pending sales");
        }

        PaymentReview existingReview = paymentReviewStore.findBySaleId(currentUser.workspaceId(), saleId).orElse(null);
        PaymentReview paymentReview = new PaymentReview(
                existingReview == null ? UUID.randomUUID() : existingReview.id(),
                currentUser.workspaceId(),
                saleId,
                command.paymentMethod(),
                emptyToNull(command.evidenceUrl()),
                emptyToNull(command.bankAccountReference()),
                command.submittedAmount(),
                command.submittedDate(),
                PaymentReviewStatus.PENDING_REVIEW,
                emptyToNull(command.reviewNotes()),
                null,
                null,
                existingReview == null ? Instant.now() : existingReview.createdAt(),
                Instant.now()
        );

        PaymentReview persisted = paymentReviewStore.save(paymentReview);
        alertApplicationService.markPendingPaymentReview(currentUser.workspaceId(), saleId);
        return persisted;
    }

    public PaymentReview getBySaleId(UUID saleId) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return paymentReviewStore.findBySaleId(workspaceId, saleId)
                .orElseThrow(() -> Exceptions.notFound("Payment review was not found"));
    }

    @Transactional
    public PaymentReview approvePayment(UUID saleId) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        Sale sale = salesApplicationService.getForUpdate(currentUser.workspaceId(), saleId);
        if (sale.status() != SaleStatus.PENDING) {
            throw Exceptions.conflict("Only pending sales can be approved");
        }

        PaymentReview paymentReview = paymentReviewStore.findBySaleIdForUpdate(currentUser.workspaceId(), saleId)
                .orElseThrow(() -> Exceptions.notFound("Payment review was not found"));
        if (paymentReview.reviewStatus() != PaymentReviewStatus.PENDING_REVIEW) {
            throw Exceptions.conflict("Only payment reviews in pending_review status can be approved");
        }

        if (paymentReview.submittedAmount().compareTo(sale.total()) != 0) {
            throw Exceptions.conflict("Submitted amount must match the sale total before approval");
        }

        Instant reviewedAt = Instant.now();
        PaymentReview approvedReview = new PaymentReview(
                paymentReview.id(),
                paymentReview.workspaceId(),
                paymentReview.saleId(),
                paymentReview.paymentMethod(),
                paymentReview.evidenceUrl(),
                paymentReview.bankAccountReference(),
                paymentReview.submittedAmount(),
                paymentReview.submittedDate(),
                PaymentReviewStatus.APPROVED,
                paymentReview.reviewNotes(),
                currentUser.userId(),
                reviewedAt,
                paymentReview.createdAt(),
                reviewedAt
        );
        paymentReviewStore.save(approvedReview);

        Sale approvedSale = new Sale(
                sale.id(),
                sale.workspaceId(),
                sale.customerId(),
                SaleStatus.PAID,
                sale.origin(),
                sale.subtotal(),
                sale.total(),
                sale.currency(),
                sale.createdBy(),
                sale.createdAt(),
                reviewedAt,
                reviewedAt
        );
        salesApplicationService.save(approvedSale);

        List<SaleItem> saleItems = salesApplicationService.getItems(currentUser.workspaceId(), saleId);
        for (SaleItem saleItem : saleItems) {
            inventoryApplicationService.applySaleApproval(
                    currentUser.workspaceId(),
                    currentUser.userId(),
                    saleItem.variantId(),
                    saleItem.quantity(),
                    saleId
            );
        }

        alertApplicationService.resolvePendingPaymentReview(currentUser.workspaceId(), saleId);
        auditApplicationService.record("payment_approved", "sale", saleId, paymentReview, approvedReview);
        return approvedReview;
    }

    @Transactional
    public PaymentReview rejectPayment(UUID saleId, RejectPaymentCommand command) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        Sale sale = salesApplicationService.getForUpdate(currentUser.workspaceId(), saleId);
        if (sale.status() != SaleStatus.PENDING) {
            throw Exceptions.conflict("Only pending sales can be rejected");
        }

        PaymentReview paymentReview = paymentReviewStore.findBySaleIdForUpdate(currentUser.workspaceId(), saleId)
                .orElseThrow(() -> Exceptions.notFound("Payment review was not found"));
        if (paymentReview.reviewStatus() != PaymentReviewStatus.PENDING_REVIEW) {
            throw Exceptions.conflict("Only payment reviews in pending_review status can be rejected");
        }

        Instant reviewedAt = Instant.now();
        PaymentReview rejectedReview = new PaymentReview(
                paymentReview.id(),
                paymentReview.workspaceId(),
                paymentReview.saleId(),
                paymentReview.paymentMethod(),
                paymentReview.evidenceUrl(),
                paymentReview.bankAccountReference(),
                paymentReview.submittedAmount(),
                paymentReview.submittedDate(),
                PaymentReviewStatus.REJECTED,
                emptyToNull(command.reviewNotes()),
                currentUser.userId(),
                reviewedAt,
                paymentReview.createdAt(),
                reviewedAt
        );

        PaymentReview persisted = paymentReviewStore.save(rejectedReview);
        alertApplicationService.resolvePendingPaymentReview(currentUser.workspaceId(), saleId);
        auditApplicationService.record("payment_rejected", "sale", saleId, paymentReview, rejectedReview);
        return persisted;
    }

    private void validateReviewPayload(
            PaymentMethod paymentMethod,
            String evidenceUrl,
            String bankAccountReference,
            BigDecimal submittedAmount,
            LocalDate submittedDate
    ) {
        if (paymentMethod == null || submittedAmount == null || submittedAmount.signum() < 0 || submittedDate == null) {
            throw Exceptions.validation("Payment review payload is incomplete", Map.of(
                    "paymentMethod", paymentMethod,
                    "submittedAmount", submittedAmount,
                    "submittedDate", submittedDate
            ));
        }

        if (paymentMethod == PaymentMethod.DEPOSIT_SLIP
                && (!StringUtils.hasText(evidenceUrl) || !StringUtils.hasText(bankAccountReference))) {
            throw Exceptions.validation(
                    "Deposit slip reviews require evidence and bank account reference",
                    Map.of("evidenceUrl", evidenceUrl, "bankAccountReference", bankAccountReference)
            );
        }
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public record RegisterPaymentReviewCommand(
            PaymentMethod paymentMethod,
            String evidenceUrl,
            String bankAccountReference,
            BigDecimal submittedAmount,
            LocalDate submittedDate,
            String reviewNotes
    ) {
    }

    public record RejectPaymentCommand(String reviewNotes) {
    }
}
