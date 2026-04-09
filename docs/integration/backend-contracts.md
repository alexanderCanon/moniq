# Contratos backend

## Objetivo

Definir una base de integracion entre frontend y backend para que ambos puedan trabajar con un contrato estable desde etapas tempranas.

## Base URL

- Variable de entorno: `VITE_API_BASE_URL`
- Ejemplo: `http://localhost:3000/api/v1`

## Envelope global

### Respuesta exitosa

```json
{
  "data": {},
  "meta": {
    "requestId": "req_123",
    "timestamp": "2026-04-09T12:00:00.000Z"
  }
}
```

### Respuesta de error

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid query parameter",
    "details": {
      "field": "pageSize",
      "reason": "must be <= 100"
    }
  },
  "meta": {
    "requestId": "req_123",
    "timestamp": "2026-04-09T12:00:00.000Z"
  }
}
```

## Endpoints iniciales

### `GET /overview/summary`

Devuelve metricas agregadas del dashboard.

```json
{
  "data": {
    "workspaceId": "ws_001",
    "generatedAt": "2026-04-09T12:00:00.000Z",
    "openAlerts": 3,
    "cards": [
      {
        "key": "sales",
        "label": "Ventas",
        "value": 182340.5,
        "deltaPct": 12.4
      }
    ]
  }
}
```

### `GET /products`

Lista productos paginados.

Query params:

- `page`
- `pageSize`
- `isActive`
- `search`

### `POST /products`

Crea un producto.

### `PATCH /products/:productId`

Actualiza producto.

### `GET /products/:productId/variants`

Lista variantes de un producto.

### `POST /products/:productId/variants`

Crea una variante.

### `PATCH /variants/:variantId`

Actualiza variante.

### `POST /variants/:variantId/inventory-movements`

Registra movimiento manual o automatico de inventario.

### `GET /customers`

Lista clientes paginados.

Query params:

- `page`
- `pageSize`
- `search`

### `POST /customers`

Crea cliente.

### `PATCH /customers/:customerId`

Actualiza cliente.

### `GET /sales`

Lista ventas o pedidos operativos.

Query params:

- `page`
- `pageSize`
- `status`
- `search`
- `origin`

### `POST /sales`

Crea una venta desde admin o registra una venta originada externamente.

### `GET /sales/:saleId`

Obtiene detalle de venta.

### `POST /sales/:saleId/payment-review`

Registra o actualiza la revision de pago.

### `POST /sales/:saleId/approve-payment`

Aprueba el pago.

Efectos esperados:

- Cambia estado de venta.
- Registra aprobacion.
- Descuenta inventario.
- Puede generar alerta o evento interno.

### `POST /sales/:saleId/reject-payment`

Rechaza la revision de pago.

### `GET /settings/profile`

Devuelve configuracion basica del workspace.

## Contratos recomendados por entidad

### Product

```json
{
  "id": "prd_001",
  "workspaceId": "ws_001",
  "name": "Blusa casual",
  "description": "Blusa manga corta",
  "baseSku": "BLU-001",
  "category": "ropa",
  "isActive": true,
  "createdAt": "2026-04-09T12:00:00.000Z",
  "updatedAt": "2026-04-09T12:00:00.000Z"
}
```

### ProductVariant

```json
{
  "id": "var_001",
  "productId": "prd_001",
  "sku": "BLU-001-M-NEGRO",
  "attributes": {
    "size": "M",
    "color": "negro"
  },
  "price": 149.9,
  "cost": 90.0,
  "stock": 12,
  "isActive": true
}
```

### Customer

```json
{
  "id": "cus_001",
  "workspaceId": "ws_001",
  "fullName": "Maria Lopez",
  "email": "maria@example.com",
  "phone": "+50255550000",
  "address": "Ciudad de Guatemala",
  "purchaseHistory": [],
  "createdAt": "2026-04-09T12:00:00.000Z"
}
```

### Sale

```json
{
  "id": "sal_001",
  "workspaceId": "ws_001",
  "customerId": "cus_001",
  "status": "pending",
  "origin": "whatsapp",
  "subtotal": 299.8,
  "total": 299.8,
  "currency": "GTQ",
  "createdAt": "2026-04-09T12:00:00.000Z",
  "approvedAt": null
}
```

### PaymentReview

```json
{
  "id": "payrev_001",
  "saleId": "sal_001",
  "paymentMethod": "deposit_slip",
  "evidenceUrl": "https://example.com/evidence.jpg",
  "bankAccountReference": "BANCO-001",
  "submittedAmount": 299.8,
  "submittedDate": "2026-04-09",
  "reviewStatus": "pending_review",
  "reviewedBy": null,
  "reviewedAt": null,
  "notes": null
}
```

## Reglas tecnicas recomendadas

1. Usar fechas en formato ISO-8601 cuando aplique.
2. Mantener montos como numeros, no como strings formateados.
3. Incluir `requestId` en `meta`.
4. Mantener nombres estables para evitar logica de mapeo innecesaria en frontend.
5. Versionar contratos si se rompe compatibilidad.
