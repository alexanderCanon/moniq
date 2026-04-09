package com.moniq.api.inventory.adapters.out.persistence;

import com.moniq.api.inventory.application.port.out.InventoryMovementStore;
import com.moniq.api.inventory.domain.InventoryMovement;
import com.moniq.api.inventory.domain.InventoryMovementType;
import org.springframework.stereotype.Component;

@Component
public class InventoryMovementPersistenceAdapter implements InventoryMovementStore {

    private final InventoryMovementJpaRepository inventoryMovementJpaRepository;

    public InventoryMovementPersistenceAdapter(InventoryMovementJpaRepository inventoryMovementJpaRepository) {
        this.inventoryMovementJpaRepository = inventoryMovementJpaRepository;
    }

    @Override
    public InventoryMovement save(InventoryMovement movement) {
        InventoryMovementJpaEntity entity = new InventoryMovementJpaEntity();
        entity.setId(movement.id());
        entity.setWorkspaceId(movement.workspaceId());
        entity.setVariantId(movement.variantId());
        entity.setMovementType(movement.movementType().toDatabaseValue());
        entity.setQuantity(movement.quantity());
        entity.setReason(movement.reason());
        entity.setReferenceType(movement.referenceType());
        entity.setReferenceId(movement.referenceId());
        entity.setCreatedBy(movement.createdBy());
        entity.setCreatedAt(movement.createdAt());
        InventoryMovementJpaEntity persisted = inventoryMovementJpaRepository.save(entity);
        return new InventoryMovement(
                persisted.getId(),
                persisted.getWorkspaceId(),
                persisted.getVariantId(),
                InventoryMovementType.fromDatabaseValue(persisted.getMovementType()),
                persisted.getQuantity(),
                persisted.getReason(),
                persisted.getReferenceType(),
                persisted.getReferenceId(),
                persisted.getCreatedBy(),
                persisted.getCreatedAt()
        );
    }
}
