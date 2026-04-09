# Modelo de datos inicial

## Objetivo

Definir una base relacional inicial para el MVP.

## Principios

- Todas las entidades de negocio viven dentro de un `workspace`.
- La variante es la unidad real de inventario.
- La venta existe aunque el modulo amplio de `orders` no sea prioridad del MVP.
- La aprobacion de pago dispara el descuento de inventario.

## Tablas principales

### `workspaces`

Campos sugeridos:

- `id` UUID PK
- `name`
- `category`
- `timezone`
- `currency`
- `locale`
- `created_at`
- `updated_at`

### `users`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `full_name`
- `email`
- `role`
- `is_active`
- `created_at`
- `updated_at`

Restricciones:

- `role` in (`owner`, `admin`)
- `email` unique por workspace o global segun estrategia de identidad

### `products`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `name`
- `description`
- `base_sku`
- `category`
- `is_active`
- `created_at`
- `updated_at`

Restricciones:

- `base_sku` unique por `workspace_id`

### `product_variants`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `product_id` FK -> `products.id`
- `sku`
- `attribute_snapshot` JSONB
- `price`
- `cost`
- `stock_on_hand`
- `is_active`
- `created_at`
- `updated_at`

Restricciones:

- `sku` unique por `workspace_id`
- `stock_on_hand >= 0`

Notas:

- `attribute_snapshot` puede guardar combinaciones como talla, color o presentacion.

### `inventory_movements`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `variant_id` FK -> `product_variants.id`
- `movement_type`
- `quantity`
- `reason`
- `reference_type`
- `reference_id`
- `created_by` FK -> `users.id`
- `created_at`

Restricciones:

- `movement_type` in (`manual_adjustment`, `sale_approved`, `restock`, `correction`)
- `quantity <> 0`

### `customers`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `full_name`
- `email`
- `phone`
- `address`
- `notes`
- `created_at`
- `updated_at`

Indices recomendados:

- index por `workspace_id, phone`
- index por `workspace_id, email`

### `sales`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `customer_id` FK -> `customers.id`
- `status`
- `origin`
- `subtotal`
- `total`
- `currency`
- `approved_at`
- `created_by` FK -> `users.id`
- `created_at`
- `updated_at`

Restricciones:

- `status` in (`pending`, `paid`, `shipped`, `cancelled`, `refunded`)
- `origin` in (`admin`, `whatsapp`, `external`)
- `total >= 0`

### `sale_items`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `sale_id` FK -> `sales.id`
- `variant_id` FK -> `product_variants.id`
- `quantity`
- `unit_price`
- `line_total`
- `created_at`

Restricciones:

- `quantity > 0`
- `unit_price >= 0`
- `line_total >= 0`

### `payment_reviews`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `sale_id` FK -> `sales.id`
- `payment_method`
- `evidence_url`
- `bank_account_reference`
- `submitted_amount`
- `submitted_date`
- `review_status`
- `review_notes`
- `reviewed_by` FK -> `users.id`
- `reviewed_at`
- `created_at`
- `updated_at`

Restricciones:

- `payment_method` in (`deposit_slip`, `cash`)
- `review_status` in (`pending_review`, `approved`, `rejected`)
- una revision activa por venta en MVP

### `alerts`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `alert_type`
- `entity_type`
- `entity_id`
- `status`
- `message`
- `created_at`
- `resolved_at`

Ejemplos de `alert_type`:

- `late_sale`
- `pending_payment_review`
- `low_stock`

### `audit_logs`

Campos sugeridos:

- `id` UUID PK
- `workspace_id` FK -> `workspaces.id`
- `actor_user_id` FK -> `users.id`
- `action`
- `entity_type`
- `entity_id`
- `before_payload` JSONB
- `after_payload` JSONB
- `created_at`

## Relaciones clave

- `workspace` 1:N `users`
- `workspace` 1:N `products`
- `product` 1:N `product_variants`
- `product_variant` 1:N `inventory_movements`
- `workspace` 1:N `customers`
- `customer` 1:N `sales`
- `sale` 1:N `sale_items`
- `sale` 1:1 `payment_reviews` en MVP

## Indices recomendados

- `products(workspace_id, base_sku)`
- `product_variants(workspace_id, sku)`
- `customers(workspace_id, phone)`
- `sales(workspace_id, status, created_at desc)`
- `payment_reviews(workspace_id, review_status, created_at desc)`
- `inventory_movements(workspace_id, variant_id, created_at desc)`

## Reglas de consistencia

1. Ninguna variante puede pertenecer a un producto de otro workspace.
2. Ninguna venta puede apuntar a un cliente de otro workspace.
3. Ningun item puede usar una variante fuera del workspace de la venta.
4. El backend debe validar todos esos limites incluso si ya existen FKs.

## Campos deliberadamente no incluidos aun

- impuestos
- descuentos complejos
- multiples almacenes
- couriers
- factura electronica
- reservas de stock
