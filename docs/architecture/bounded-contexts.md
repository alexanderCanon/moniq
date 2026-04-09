# Contextos y modulos del MVP

## Objetivo

Definir los limites logicos del sistema para que backend y frontend organicen el trabajo sobre los mismos bloques de negocio.

## Contextos principales

### 1. Access and Workspace

#### Responsabilidad

- Usuarios internos.
- Roles.
- Contexto del negocio.
- Configuracion base del workspace.

#### Entidades

- `Workspace`
- `User`

### 2. Catalog

#### Responsabilidad

- Productos.
- Variantes.
- Estado activo o inactivo del catalogo.

#### Entidades

- `Product`
- `ProductVariant`

### 3. Inventory

#### Responsabilidad

- Stock por variante.
- Movimientos de inventario.
- Trazabilidad de ajustes y descuentos por venta aprobada.

#### Entidades

- `InventoryMovement`

#### Regla critica

- El stock se descuenta solo cuando el pago ha sido aprobado.

### 4. Customers

#### Responsabilidad

- Registro de clientes.
- Datos de contacto.
- Historial de compra.

#### Entidades

- `Customer`

### 5. Sales

#### Responsabilidad

- Registro de ventas.
- Lineas de venta.
- Origen de la venta.
- Estado operativo de la venta.

#### Entidades

- `Sale`
- `SaleItem`

### 6. Payment Review

#### Responsabilidad

- Evidencia de pago.
- Revision manual.
- Aprobacion o rechazo.

#### Entidades

- `PaymentReview`

### 7. Dashboard and Alerts

#### Responsabilidad

- KPI basicos.
- Alertas operativas.
- Resumen del negocio.

#### Entidades

- `Alert`

## Relaciones clave entre contextos

- `Catalog` define que se puede vender.
- `Inventory` controla disponibilidad real por variante.
- `Sales` consume variantes y cliente.
- `Payment Review` decide si una venta puede consolidarse.
- `Dashboard and Alerts` consume informacion derivada de ventas, clientes e inventario.

## Recomendacion de ownership tecnico

### Backend

Los contextos deben implementarse como modulos de dominio separados aunque vivan dentro de un mismo servicio al inicio.

### Frontend

La navegacion, rutas, vistas y llamadas API deben mapearse a estos mismos contextos para evitar mezclar responsabilidades.

## Lo que no debe pasar

- Mezclar reglas de inventario dentro de vistas.
- Calcular permisos sensibles solo en frontend.
- Permitir que el flujo de pago quede repartido entre varias interpretaciones no sincronizadas.
