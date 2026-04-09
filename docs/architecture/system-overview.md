# Vision general del sistema

## Objetivo de este documento

Dar a frontend y backend una vista comun de como debe entenderse MoniQ a nivel de sistema durante el MVP.

## Tipo de sistema

MoniQ es un sistema interno de administracion para pequenos negocios.

Durante el MVP:

- No existe tienda publica.
- No existen integraciones externas obligatorias.
- El panel administrativo es la interfaz principal del negocio.
- MoniQ es la fuente principal de verdad.

## Componentes funcionales del MVP

### 1. Workspace

Contexto multi-negocio. Todo dato relevante pertenece a un negocio especifico.

### 2. Catalogo

Gestiona productos y variantes. Es responsable de la estructura comercial de lo que el negocio vende.

### 3. Inventario

Gestiona existencias por variante y el historial de movimientos.

### 4. Clientes

Gestiona compradores finales y su historial de compra.

### 5. Venta operativa

Gestiona ventas registradas desde admin o desde origen externo.

### 6. Revision de pago

Gestiona la validacion manual de deposito o pago en efectivo.

### 7. Dashboard

Consolida metricas operativas basicas y alertas.

## Principios de arquitectura del MVP

- El modelo de negocio manda sobre la UI.
- El backend debe ser quien aplique reglas criticas de dominio.
- El frontend no debe inferir reglas sensibles por su cuenta.
- Los cambios de estado importantes deben ser explicitamente trazables.
- El inventario no se afecta antes de aprobar pago.

## Flujo sistemico principal

1. El usuario crea catalogo y variantes.
2. El usuario registra o ajusta inventario.
3. El usuario crea o selecciona cliente.
4. El usuario registra una venta.
5. La venta queda pendiente.
6. El usuario registra evidencia o confirma pago.
7. El usuario revisa el pago.
8. El backend aprueba o rechaza.
9. Si aprueba, el backend descuenta inventario y actualiza metricas.

## Responsabilidad por capa

### Backend

- Reglas de negocio.
- Seguridad y permisos.
- Persistencia.
- consistencia transaccional.
- auditoria.
- contratos API.

### Frontend

- Captura de datos.
- validaciones de UX no autoritativas.
- flujos de navegacion.
- visualizacion de estado.
- consumo consistente del contrato API.

## Restricciones importantes del MVP

- Soporte movil completo.
- Solo idioma espanol.
- Solo mercado Guatemala.
- Enfoque inicial en ropa, abarrotes y variedades.
