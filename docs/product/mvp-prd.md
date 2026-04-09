# PRD del MVP

## Objetivo del documento

Definir el MVP de MoniQ con suficiente claridad para alinear producto, diseño, frontend y backend.

## Resumen ejecutivo

MoniQ es un panel administrativo para pequenos negocios de Guatemala que necesitan gestionar su catalogo, inventario por variante, clientes y ventas basicas sin depender de cuadernos o Excel.

El MVP no incluye tienda online publica. El foco es el backoffice interno del negocio.

## Problema

Muchos pequenos negocios operan con procesos manuales, informacion dispersa y poco control sobre inventario y ventas.

Eso provoca:

- Catalogos desordenados.
- Stock poco confiable.
- Dificultad para dar seguimiento a ventas.
- Validacion manual de pagos sin trazabilidad clara.
- Baja capacidad para tomar decisiones operativas.

## Usuario objetivo

### Primario

- Dueno de pequeno negocio en Guatemala.

### Secundario

- Admin con permisos operativos altos.

## Segmentos iniciales

- Ropa
- Abarrotes
- Variedades

## Propuesta de valor del MVP

MoniQ permite que un pequeno negocio empiece a operar digitalmente desde un panel simple, movil y centralizado.

## Objetivos del MVP

1. Permitir que un negocio cargue y mantenga su catalogo.
2. Controlar inventario por variante con trazabilidad basica.
3. Gestionar clientes finales.
4. Registrar ventas desde admin o desde origen externo.
5. Revisar y aprobar pagos manualmente.
6. Reflejar el impacto de la venta aprobada en inventario y dashboard.

## No objetivos del MVP

- Construir una tienda online publica.
- Resolver logistica completa de envios.
- Integrar pasarelas externas.
- Cubrir todos los tipos de negocio.
- Incluir analitica avanzada.

## Funcionalidades incluidas

### 1. Productos

- Crear producto.
- Editar producto.
- Activar o desactivar producto.
- Gestionar variantes.
- Buscar producto por SKU.

### 2. Inventario

- Llevar stock por variante.
- Ajustar inventario manualmente.
- Registrar movimientos de inventario.

### 3. Clientes

- Crear cliente.
- Editar cliente.
- Consultar historial de compra.
- Buscar cliente por telefono.

### 4. Venta operativa basica

- Crear venta desde admin.
- Registrar venta originada en WhatsApp u otro canal externo.
- Asociar productos, variantes y cliente.

### 5. Revision de pago

- Registrar evidencia de deposito o pago.
- Validar cuenta bancaria, fecha, monto y recepcion del dinero.
- Aprobar o rechazar pago.

### 6. Dashboard

- Ver ventas.
- Ver pedidos o ventas activas.
- Ver clientes.
- Ver stock.
- Ver alertas.
- Ver ingresos.

### 7. Reportes PDF

- Generar PDF para salidas operativas basicas.

## Flujo critico del MVP

### Flujo principal

1. El usuario crea productos y variantes.
2. El usuario carga o ajusta inventario.
3. El usuario registra cliente.
4. El usuario registra una venta.
5. El sistema deja la venta en estado pendiente.
6. El usuario recibe boleta o confirma pago en efectivo.
7. El usuario revisa el pago.
8. Si el pago es valido, aprueba la venta.
9. El sistema descuenta inventario.
10. El dashboard refleja el cambio.

## Reglas criticas

- El inventario solo se afecta al aprobar pago.
- La revision del pago es manual.
- MoniQ es la fuente principal de verdad del negocio.
- El sistema debe funcionar bien en movil.

## Exito del MVP

El MVP sera exitoso si un negocio puede operar durante el dia usando MoniQ para:

- Mantener catalogo.
- Consultar y ajustar inventario.
- Registrar clientes.
- Registrar y revisar ventas.
- Aprobar pagos.

## Riesgos principales

- Sobre-ampliar el alcance y terminar construyendo un ERP incompleto.
- No definir suficientemente bien el flujo de venta y revision de pago.
- Querer soportar demasiadas categorias de negocio demasiado pronto.
- No resolver bien la experiencia movil.

## Dependencias de definicion

- Reglas fiscales y documentales.
- Criterio exacto de venta atrasada.
- Catalogo exacto de PDFs.
- Permisos diferenciales entre `owner` y `admin`.
