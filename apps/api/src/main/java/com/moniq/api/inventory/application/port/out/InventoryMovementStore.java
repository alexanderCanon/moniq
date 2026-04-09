package com.moniq.api.inventory.application.port.out;

import com.moniq.api.inventory.domain.InventoryMovement;

public interface InventoryMovementStore {

    InventoryMovement save(InventoryMovement movement);
}
