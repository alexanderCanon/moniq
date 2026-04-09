# Flujos transaccionales

## Objetivo

Definir las operaciones criticas del backend y los efectos esperados sobre el modelo.

## Flujo 1: crear producto con variantes

### Entrada

- datos del producto
- una o mas variantes

### Resultado esperado

- producto creado
- variantes creadas
- todo dentro del mismo `workspace`

### Validaciones

- `base_sku` unico por workspace
- cada `sku` de variante unico por workspace
- precios y costos no negativos

## Flujo 2: ajustar inventario manualmente

### Entrada

- `variant_id`
- `quantity`
- `reason`
- usuario responsable

### Resultado esperado

- actualizacion de `stock_on_hand`
- registro en `inventory_movements`
- registro en `audit_logs` si aplica

### Regla

- nunca permitir que el stock final sea negativo por ajuste si la politica del MVP no lo permite

## Flujo 3: crear venta

### Entrada

- cliente
- items
- origen
- totales

### Resultado esperado

- venta creada en estado `pending`
- items persistidos
- sin descuento de inventario

### Validaciones

- las variantes existen y pertenecen al workspace
- cantidades validas
- total consistente

## Flujo 4: registrar revision de pago

### Entrada

- `sale_id`
- `payment_method`
- `evidence_url` si aplica
- `bank_account_reference` si aplica
- `submitted_amount`
- `submitted_date`

### Resultado esperado

- `payment_review` creada o actualizada
- estado `pending_review`

### Validaciones

- la venta existe
- la venta esta en estado que admite revision
- si el metodo es `deposit_slip`, debe existir evidencia o referencia suficiente segun decision tecnica

## Flujo 5: aprobar pago

## Importancia

Este es el flujo mas critico del MVP.

### Precondiciones

- la venta existe
- la venta esta en `pending`
- existe `payment_review`
- la revision esta en `pending_review`

### Operacion atomica esperada

1. bloquear filas necesarias o garantizar consistencia equivalente
2. validar estado actual
3. marcar `payment_review.review_status = approved`
4. marcar `payment_review.reviewed_by`
5. marcar `payment_review.reviewed_at`
6. marcar `sales.status = paid`
7. marcar `sales.approved_at`
8. descontar stock por cada variante de `sale_items`
9. crear `inventory_movements` por cada descuento
10. crear `audit_logs`

### Postcondiciones

- la venta queda pagada
- el inventario ya fue afectado
- existe trazabilidad completa

### Regla critica

- si cualquier descuento de stock falla, toda la operacion debe revertirse

## Flujo 6: rechazar pago

### Entrada

- `sale_id`
- motivo o nota

### Resultado esperado

- `payment_review.review_status = rejected`
- la venta no descuenta inventario
- se registra trazabilidad

## Flujo 7: cancelar venta

### Estado

Accion sensible. Debe quedar preparada para auditoria.

### Regla minima

- si la venta ya afecto inventario, la politica de reversa debe definirse explicitamente antes de implementacion completa

## Reglas de concurrencia

### Inventario

- evitar doble aprobacion de la misma venta
- evitar doble descuento por reintentos

### Recomendacion

- usar control transaccional fuerte alrededor de `approve payment`
- considerar idempotencia para operaciones sensibles

## Eventos internos recomendados

No son obligatorios para el MVP, pero sirven como puntos logicos de extensibilidad:

- `sale_created`
- `payment_review_submitted`
- `payment_approved`
- `payment_rejected`
- `inventory_adjusted`
