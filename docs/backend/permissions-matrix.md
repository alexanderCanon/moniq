# Matriz de permisos del MVP

## Objetivo

Definir que acciones funcionales deben quedar habilitadas o restringidas por rol, independientemente de la tecnologia usada para seguridad.

## Roles

- `owner`
- `admin`

## Regla general

- `owner` tiene acceso total en el workspace.
- `admin` tiene acceso operativo alto, pero ciertas acciones sensibles pueden quedar restringidas si se decide endurecer permisos.

## Matriz inicial

| Accion | Owner | Admin | Nota |
|---|---|---|---|
| Ver dashboard | Si | Si | |
| Crear producto | Si | Si | |
| Editar producto | Si | Si | |
| Activar o desactivar producto | Si | Si | |
| Cambiar precio | Si | Si | Accion sensible, auditable |
| Crear variante | Si | Si | |
| Editar variante | Si | Si | |
| Ajustar inventario manualmente | Si | Si | Accion sensible, auditable |
| Ver clientes | Si | Si | |
| Crear cliente | Si | Si | |
| Editar cliente | Si | Si | |
| Crear venta | Si | Si | |
| Registrar revision de pago | Si | Si | |
| Aprobar pago | Si | Si | Sensible, auditable |
| Rechazar pago | Si | Si | Sensible, auditable |
| Cancelar venta | Si | Si | Sensible, auditable |
| Ver auditoria | Si | Pendiente | Definir |
| Gestionar usuarios | Si | No | |
| Cambiar configuracion global del workspace | Si | Pendiente | Definir |

## Acciones obligatoriamente auditables

- cambiar precio
- ajustar inventario
- aprobar pago
- rechazar pago
- cancelar venta

## Decisiones pendientes

- si `admin` puede gestionar configuracion del workspace
- si `admin` puede ver todo el historial de auditoria
- si algunas acciones sensibles requieren doble confirmacion de UI
