# Guia de implementacion backend

## Objetivo

Dar al backend senior una guia concreta para iniciar el MVP sin redefinir el negocio desde cero.

## Resultado esperado del backend MVP

El backend debe dejar operativas estas capacidades:

1. Gestion multi-negocio por `workspace`.
2. Gestion de usuarios internos con roles `owner` y `admin`.
3. CRUD de productos.
4. CRUD de variantes.
5. Control de inventario por variante.
6. CRUD de clientes.
7. Registro de ventas.
8. Revision manual de pago.
9. Aprobacion o rechazo de pago.
10. Dashboard basico con metricas.
11. Trazabilidad de acciones sensibles.

## Prioridad de implementacion

### Fase 1

- `Workspace`
- `User`
- `Product`
- `ProductVariant`
- `InventoryMovement`
- `Customer`

### Fase 2

- `Sale`
- `SaleItem`
- `PaymentReview`
- aprobacion de pago
- descuento de inventario

### Fase 3

- `Alert`
- dashboard
- exportaciones PDF
- endurecimiento de auditoria

## Modulos sugeridos

- `workspace`
- `identity`
- `catalog`
- `inventory`
- `customers`
- `sales`
- `paymentreview`
- `dashboard`
- `audit`

## Principios de implementacion

- El backend es la autoridad de negocio.
- Las transiciones de estado deben validarse en backend.
- Toda operacion sensible debe ser trazable.
- El modelo debe ser multi-tenant por `workspace`.
- El inventario no debe descontarse antes de aprobar pago.

## Casos que el backend debe resolver desde el inicio

### Crear producto con variantes

Debe permitir alta de producto y variantes en una operacion coherente para el catalogo.

### Ajustar inventario manualmente

Debe registrar movimiento y responsable.

### Registrar venta

Debe permitir crear venta desde admin o desde origen externo.

### Aprobar pago

Debe validar la revision manual y ejecutar la mutacion completa de negocio.

## Mutacion critica del sistema

La operacion mas sensible del MVP es `approve payment`.

Debe ejecutar de forma atomica:

1. Validar estado actual de venta.
2. Validar que exista revision de pago.
3. Marcar revision como aprobada.
4. Actualizar estado de venta.
5. Descontar inventario por variante.
6. Registrar movimientos de inventario.
7. Registrar auditoria.

## Lo que no debe implementarse de inicio

- Microservicios.
- Integraciones externas.
- Reserva de inventario previa al pago.
- Motor complejo de promociones.
- Logica fiscal avanzada no validada.
