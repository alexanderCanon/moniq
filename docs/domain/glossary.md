# Glosario del dominio

## Objetivo

Fijar el lenguaje compartido entre producto, frontend y backend.

## Terminos principales

### Workspace

Unidad de negocio dentro de MoniQ. Todo dato relevante vive dentro de un workspace.

### User

Persona interna que usa el panel administrativo.

### Owner

Usuario con control total del negocio y del sistema dentro de su workspace.

### Admin

Usuario interno con capacidad operativa alta, pero con permisos exactos aun por definir.

### Product

Elemento comercializable padre dentro del catalogo.

### Product Variant

Version especifica de un producto con atributos propios y stock independiente.

### Inventory

Cantidad disponible real por variante.

### Inventory Movement

Registro de cualquier cambio relevante en existencias.

### Customer

Comprador final del negocio.

### Sale

Registro operativo minimo de una venta o pedido interno.

### Sale Item

Linea individual de una venta.

### Payment Review

Proceso manual de validacion del pago antes de consolidar la venta.

### Deposit Slip

Boleta o evidencia de deposito entregada por el cliente.

### Payment Approval

Decision valida que confirma el pago y habilita el descuento de inventario.

### Alert

Señal operativa que requiere atencion del usuario.

### Pending Sale

Venta registrada pero aun no aprobada por pago.

### External Origin Sale

Venta iniciada fuera del sistema, por ejemplo desde WhatsApp, que luego se registra en MoniQ.

## Reglas semanticas

- Hablar de `sale` en MVP es mas preciso que hablar de `order` como modulo amplio.
- `PaymentReview` no es lo mismo que `payment`.
- `ProductVariant` es la unidad real de inventario.
- `Workspace` es la frontera natural de datos.
