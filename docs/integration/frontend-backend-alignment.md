# Alineacion frontend-backend

## Objetivo

Asegurar que frontend y backend implementen el mismo comportamiento funcional y no solo nombres parecidos.

## Principio central

El frontend representa el flujo. El backend decide el estado valido.

## Invariantes compartidos

### 1. El inventario no se descuenta antes de aprobar pago

- El frontend no debe asumir descuento anticipado.
- El backend debe aplicar esta regla de forma autoritativa.

### 2. La revision de pago es manual

- El frontend debe capturar evidencia y estado visible.
- El backend debe decidir `approved` o `rejected`.

### 3. El workspace delimita acceso y datos

- Todo request sensible debe operar dentro del workspace correcto.
- El frontend no debe mezclar datos entre negocios.

### 4. Las acciones sensibles requieren trazabilidad

- Cancelacion de venta.
- Cambio de precio.
- Cambio de inventario.

## Flujo de integracion critico

### Crear venta

El frontend envia:

- Cliente
- Items
- Origen
- Totales

El backend responde:

- Venta creada
- Estado inicial
- Identificador canonico

### Registrar revision de pago

El frontend envia:

- Metodo de pago
- Evidencia
- Monto
- Fecha
- Referencia bancaria

El backend responde:

- Objeto `PaymentReview`
- Estado de revision

### Aprobar pago

El frontend solicita aprobacion.

El backend:

- valida integridad
- aprueba pago
- actualiza estado de venta
- descuenta inventario
- registra trazabilidad

El frontend solo refleja el resultado canonico recibido.

## Responsabilidades del frontend

- No duplicar logica critica de dominio.
- No calcular transiciones de estado por su cuenta.
- Mostrar feedback claro de estado, error y resultado.
- Consumir DTOs canonicos sin reinterpretar semantica de negocio.

## Responsabilidades del backend

- Validar reglas de negocio.
- Rechazar transiciones invalidas.
- Exponer contratos claros y estables.
- Mantener integridad de inventario y venta.

## Checklist de handoff

Frontend y backend estan alineados si ambos comparten:

- Los mismos nombres de entidades.
- Los mismos estados.
- El mismo flujo de venta y aprobacion.
- La misma regla de inventario.
- El mismo envelope de API.
