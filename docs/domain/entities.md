# Entidades del dominio

## Enfoque

Estas entidades describen el modelo de negocio actual de MoniQ, no solo la estructura del frontend.

## Entidades principales

### Workspace

Representa un negocio dentro de MoniQ.

#### Proposito

- Delimitar datos, configuracion y usuarios por negocio.
- Soportar el modelo multi-negocio.

#### Atributos tentativos

- `id`
- `name`
- `category`
- `timezone`
- `currency`
- `locale`
- `createdAt`

### User

Representa una persona con acceso al panel administrativo.

#### Roles actuales

- `owner`
- `admin`

#### Atributos tentativos

- `id`
- `workspaceId`
- `fullName`
- `email`
- `role`
- `isActive`

### Product

Representa un producto comercializable.

#### Proposito

- Organizar catalogo.
- Controlar precio y disponibilidad.
- Actuar como entidad padre de variantes.

#### Atributos tentativos

- `id`
- `workspaceId`
- `name`
- `description`
- `baseSku`
- `category`
- `isActive`
- `createdAt`
- `updatedAt`

### ProductVariant

Representa una variante concreta del producto.

#### Proposito

- Llevar inventario independiente.
- Permitir combinaciones como talla, color, presentacion o estilo.

#### Atributos tentativos

- `id`
- `productId`
- `sku`
- `attributes`
- `price`
- `cost`
- `stock`
- `isActive`

### InventoryMovement

Representa un cambio de inventario sobre una variante.

#### Proposito

- Registrar trazabilidad del inventario.
- Permitir auditoria sobre ajustes y ventas.

#### Atributos tentativos

- `id`
- `variantId`
- `type`
- `quantity`
- `reason`
- `referenceId`
- `createdBy`
- `createdAt`

### Customer

Representa al comprador final.

#### Atributos confirmados

- `fullName`
- `email`
- `phone`
- `address`
- `purchaseHistory`

#### Atributos tentativos

- `id`
- `workspaceId`
- `notes`
- `createdAt`

### Sale

Representa una venta o pedido operativo minimo del sistema.

#### Nota

Esta entidad existe aunque el modulo completo de `Orders` no sea prioridad del MVP.

#### Proposito

- Registrar la intencion de compra.
- Asociar cliente, productos, pago y estado.
- Servir como base para validacion manual.

#### Atributos tentativos

- `id`
- `workspaceId`
- `customerId`
- `status`
- `origin`
- `subtotal`
- `total`
- `currency`
- `createdAt`
- `approvedAt`

### SaleItem

Representa cada linea de una venta.

#### Atributos tentativos

- `id`
- `saleId`
- `variantId`
- `quantity`
- `unitPrice`
- `lineTotal`

### PaymentReview

Representa la revision manual de un pago.

#### Proposito

- Validar boleta de deposito o pago en efectivo.
- Resolver si la venta puede aprobarse.

#### Atributos tentativos

- `id`
- `saleId`
- `paymentMethod`
- `evidenceUrl`
- `bankAccountReference`
- `submittedAmount`
- `submittedDate`
- `reviewStatus`
- `reviewedBy`
- `reviewedAt`
- `notes`

### Alert

Representa una alerta operativa del sistema.

#### Caso confirmado

- Pedido o venta atrasada.

#### Posibles extensiones

- Stock bajo
- Pago pendiente de revision

## Estados y enums tentativos

### Sale status

- `pending`
- `paid`
- `shipped`
- `cancelled`
- `refunded`

### Payment review status

- `pending_review`
- `approved`
- `rejected`

### Sale origin

- `admin`
- `whatsapp`
- `external`

### Inventory movement type

- `manual_adjustment`
- `sale_approved`
- `restock`
- `correction`
