package com.moniq.api.inventory.application;

import com.moniq.api.audit.application.AuditApplicationService;
import com.moniq.api.catalog.application.port.out.CatalogVariantStore;
import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.inventory.application.port.out.InventoryMovementStore;
import com.moniq.api.inventory.domain.InventoryMovement;
import com.moniq.api.inventory.domain.InventoryMovementType;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class InventoryApplicationService {

    private final CatalogVariantStore catalogVariantStore;
    private final InventoryMovementStore inventoryMovementStore;
    private final CurrentUserProvider currentUserProvider;
    private final AuditApplicationService auditApplicationService;

    public InventoryApplicationService(
            CatalogVariantStore catalogVariantStore,
            InventoryMovementStore inventoryMovementStore,
            CurrentUserProvider currentUserProvider,
            AuditApplicationService auditApplicationService
    ) {
        this.catalogVariantStore = catalogVariantStore;
        this.inventoryMovementStore = inventoryMovementStore;
        this.currentUserProvider = currentUserProvider;
        this.auditApplicationService = auditApplicationService;
    }

    @Transactional
    public InventoryAdjustmentResult adjustManually(UUID variantId, int quantity, String reason) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (quantity == 0 || !StringUtils.hasText(reason)) {
            throw Exceptions.validation("Quantity must be non-zero and reason is required", Map.of("quantity", quantity, "reason", reason));
        }

        ProductVariant currentVariant = catalogVariantStore.findByIdForUpdate(currentUser.workspaceId(), variantId)
                .orElseThrow(() -> Exceptions.notFound("Variant was not found"));

        int updatedStock = currentVariant.stockOnHand() + quantity;
        if (updatedStock < 0) {
            throw Exceptions.conflict("Inventory adjustment would result in negative stock");
        }

        ProductVariant updatedVariant = new ProductVariant(
                currentVariant.id(),
                currentVariant.workspaceId(),
                currentVariant.productId(),
                currentVariant.sku(),
                currentVariant.attributes(),
                currentVariant.price(),
                currentVariant.cost(),
                updatedStock,
                currentVariant.active(),
                currentVariant.createdAt(),
                Instant.now()
        );

        ProductVariant persistedVariant = catalogVariantStore.save(updatedVariant);
        InventoryMovement movement = inventoryMovementStore.save(new InventoryMovement(
                UUID.randomUUID(),
                currentUser.workspaceId(),
                persistedVariant.id(),
                InventoryMovementType.MANUAL_ADJUSTMENT,
                quantity,
                reason.trim(),
                "variant",
                persistedVariant.id(),
                currentUser.userId(),
                Instant.now()
        ));
        auditApplicationService.record("inventory_adjusted", "product_variant", persistedVariant.id(), currentVariant, persistedVariant);
        return new InventoryAdjustmentResult(persistedVariant, movement);
    }

    @Transactional
    public ProductVariant applySaleApproval(UUID workspaceId, UUID actorUserId, UUID variantId, int quantity, UUID saleId) {
        ProductVariant currentVariant = catalogVariantStore.findByIdForUpdate(workspaceId, variantId)
                .orElseThrow(() -> Exceptions.notFound("Variant was not found"));

        int updatedStock = currentVariant.stockOnHand() - quantity;
        if (updatedStock < 0) {
            throw Exceptions.conflict("Approved sale would result in negative stock");
        }

        ProductVariant updatedVariant = new ProductVariant(
                currentVariant.id(),
                currentVariant.workspaceId(),
                currentVariant.productId(),
                currentVariant.sku(),
                currentVariant.attributes(),
                currentVariant.price(),
                currentVariant.cost(),
                updatedStock,
                currentVariant.active(),
                currentVariant.createdAt(),
                Instant.now()
        );

        ProductVariant persistedVariant = catalogVariantStore.save(updatedVariant);
        inventoryMovementStore.save(new InventoryMovement(
                UUID.randomUUID(),
                workspaceId,
                persistedVariant.id(),
                InventoryMovementType.SALE_APPROVED,
                -quantity,
                "Stock deducted because sale payment was approved",
                "sale",
                saleId,
                actorUserId,
                Instant.now()
        ));

        return persistedVariant;
    }

    public record InventoryAdjustmentResult(
            ProductVariant variant,
            InventoryMovement movement
    ) {
    }
}
