package com.moniq.api.inventory.adapters.in.web;

import com.moniq.api.inventory.application.InventoryApplicationService;
import com.moniq.api.inventory.domain.InventoryMovement;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@Validated
@RestController
@Tag(name = "Inventory")
@SecurityRequirement(name = "basicAuth")
public class InventoryController {

    private final InventoryApplicationService inventoryApplicationService;

    public InventoryController(InventoryApplicationService inventoryApplicationService) {
        this.inventoryApplicationService = inventoryApplicationService;
    }

    @PostMapping("/variants/{variantId}/inventory-movements")
    @Operation(summary = "Register inventory movement", description = "Registers a manual inventory adjustment for a variant. The action is audited.")
    public ApiEnvelope.SuccessResponse<InventoryMovementResponse> adjustInventory(
            @PathVariable UUID variantId,
            @Valid @RequestBody InventoryAdjustmentRequest request
    ) {
        InventoryApplicationService.InventoryAdjustmentResult result = inventoryApplicationService.adjustManually(
                variantId,
                request.quantity(),
                request.reason()
        );
        InventoryMovement movement = result.movement();
        return ApiEnvelope.success(new InventoryMovementResponse(
                movement.id(),
                movement.variantId(),
                movement.movementType().toDatabaseValue(),
                movement.quantity(),
                movement.reason(),
                movement.referenceType(),
                movement.referenceId(),
                movement.createdAt(),
                result.variant().stockOnHand()
        ));
    }

    public record InventoryAdjustmentRequest(
            int quantity,
            @NotBlank @Size(max = 255) String reason
    ) {
    }

    public record InventoryMovementResponse(
            UUID id,
            UUID variantId,
            String movementType,
            int quantity,
            String reason,
            String referenceType,
            UUID referenceId,
            Instant createdAt,
            int currentStock
    ) {
    }
}
