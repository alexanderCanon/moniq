# Alcance y roadmap inicial

## Alcance del MVP

El MVP de MoniQ se enfoca en dejar listo el panel administrativo para comenzar a poblar la base de datos del negocio y operar el inventario con un flujo comercial basico.

### Incluido en MVP

- Gestion de productos.
- Gestion de variantes de producto.
- Inventario por variante.
- Gestion de clientes.
- Dashboard con metricas operativas basicas.
- Flujo minimo de venta.
- Validacion manual de pagos por boleta de deposito o efectivo.
- Notificaciones internas de pago pendiente por revisar.
- Operacion completa desde movil.
- Generacion de PDF.

### Fuera de alcance del MVP

- Tienda online publica del comerciante.
- Integraciones externas.
- Logistica y envios avanzados.
- Proveedores.
- Empleados como modulo completo.
- Estadisticas avanzadas.
- Automatizaciones complejas.

## Aclaracion sobre Orders

`Orders` no esta definido como un modulo amplio del MVP, pero si existe una necesidad operativa real de venta y validacion de pago.

Por eso, el MVP debe incluir una representacion minima de pedido o venta para soportar:

- Creacion de venta desde admin.
- Creacion de venta originada externamente.
- Registro de estado del pago.
- Revision y aprobacion manual.
- Actualizacion de inventario luego de aprobar pago.

## Fases propuestas

### Fase 1

- Productos
- Variantes
- Inventario
- Clientes
- Dashboard basico
- Venta basica
- Revision de pago

### Fase 2

- Modulo de pedidos mas completo
- Estadisticas de ventas
- Mejoras de permisos
- Mejoras de reporteria PDF

### Fase 3

- Integraciones externas
- Tienda online
- Operacion extendida por rol

## Criterio de exito del MVP

El MVP se considera util cuando un negocio puede:

1. Crear y mantener su catalogo.
2. Llevar inventario por variante.
3. Registrar clientes.
4. Simular o registrar una venta.
5. Recibir una boleta o pago en efectivo.
6. Revisar y aprobar manualmente el pago.
7. Reflejar el impacto de la venta en inventario y panel.
