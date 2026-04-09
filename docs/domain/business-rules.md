# Reglas de negocio

## Reglas generales

- MoniQ es la fuente principal de informacion del negocio.
- Cada workspace representa un negocio independiente.
- El sistema es interno; el comprador final no opera dentro del panel.
- El idioma objetivo es espanol y la localizacion principal es Guatemala.

## Reglas de productos e inventario

- El inventario se controla por variante, no solo por producto.
- Cada variante debe poder identificarse de forma unica, idealmente por `sku`.
- Los cambios manuales de inventario deben quedar registrados.
- Los cambios de precio deben considerarse auditables.

## Reglas de clientes

- El cliente representa un comprador final.
- Debe poder buscarse rapidamente por telefono.
- Debe mantener historial de compra.

## Reglas de venta y pago

- Una venta puede originarse desde admin o desde un canal externo como WhatsApp.
- El pago puede ocurrir por boleta de deposito o efectivo.
- La revision del pago es manual.
- La validacion de la boleta exige:
  - Cuenta bancaria correcta.
  - Fecha correcta.
  - Monto correcto.
  - Confirmacion de recepcion del dinero.

## Regla critica de inventario

- El inventario solo debe afectarse despues de aprobar el pago.
- No debe reservarse ni descontarse stock automaticamente antes de esa aprobacion.

## Reglas de estados

### Estados tentativos de venta

- `pending`
- `paid`
- `shipped`
- `cancelled`
- `refunded`

### Acciones sensibles

- Cancelar pedidos o ventas.
- Modificar precios.
- Cambiar inventario.

Estas acciones deben quedar preparadas para auditoria.

## Reglas de alertas

- Un pedido o venta atrasada debe generar alerta.
- En el futuro pueden agregarse alertas por stock bajo y pagos pendientes de revision.

## Reglas de salida documental

- El sistema debe poder generar PDF.
- Aun no esta definido el catalogo exacto de documentos obligatorios.

## Reglas pendientes por definir

- Impuestos y reglas fiscales aplicables.
- Politica exacta de cancelacion y reembolso.
- Criterios de atraso para una venta o pedido.
- Reglas diferenciales por categoria de negocio.
