# Casos de uso principales

## 1. Gestionar catalogo de productos

El usuario crea, edita, activa o desactiva productos y controla sus variantes.

### Resultado esperado

- El negocio puede mantener su catalogo actualizado.
- Cada producto puede tener variantes con inventario independiente.

## 2. Controlar inventario por variante

El usuario consulta y ajusta existencias por variante.

### Resultado esperado

- El sistema refleja stock real por variante.
- Los movimientos importantes quedan registrados.

## 3. Gestionar clientes

El usuario crea, consulta y actualiza clientes finales.

### Resultado esperado

- Cada cliente tiene datos basicos y un historial de compra.
- Se puede buscar rapidamente por telefono.

## 4. Registrar una venta desde admin

El usuario crea una venta manual desde el panel.

### Resultado esperado

- La venta queda asociada a un cliente.
- La venta incluye productos y variantes.
- El pago queda pendiente de revision cuando corresponde.

## 5. Registrar una venta originada fuera del sistema

La venta puede originarse por WhatsApp u otro canal externo y luego ingresarse a MoniQ.

### Resultado esperado

- El panel sigue siendo la fuente de verdad del negocio.
- El origen externo no rompe el flujo interno de control.

## 6. Revisar boleta de deposito

El usuario revisa una boleta subida al sistema o compartida por WhatsApp.

### Criterios de validacion

- La cuenta bancaria es la correcta.
- La fecha es valida.
- El monto coincide.
- El dinero se recibio exitosamente.

### Resultado esperado

- Si el pago es valido, la venta se aprueba.
- Si el pago no es valido, queda rechazada o pendiente de correccion.

## 7. Aprobar pago y afectar inventario

El sistema solo descuenta inventario cuando el pago fue aprobado.

### Resultado esperado

- El inventario no se compromete antes del pago aprobado.
- La venta cambia a un estado operativo valido.

## 8. Consultar dashboard basico

El usuario revisa indicadores de negocio desde el panel.

### Indicadores iniciales

- Ventas
- Pedidos activos
- Clientes
- Stock
- Alertas
- Ingresos

## 9. Generar PDF

El usuario puede exportar documentos o reportes clave en PDF.

### Resultado esperado

- El sistema cubre necesidades operativas basicas de salida documental.
