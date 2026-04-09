# MoniQ Documentation Index

Esta documentacion esta organizada por dominio para que frontend y backend trabajen sobre el mismo lenguaje de negocio.

## Ruta recomendada de lectura

1. [Vision del producto](./product/vision.md)
2. [PRD del MVP](./product/mvp-prd.md)
3. [Alcance y roadmap inicial](./product/scope.md)
4. [Roles y perfil de usuario](./product/roles.md)
5. [Casos de uso principales](./product/use-cases.md)
6. [Vision general del sistema](./architecture/system-overview.md)
7. [Contextos y modulos](./architecture/bounded-contexts.md)
8. [Glosario](./domain/glossary.md)
9. [Entidades del dominio](./domain/entities.md)
10. [Reglas de negocio](./domain/business-rules.md)
11. [Alineacion frontend-backend](./integration/frontend-backend-alignment.md)
12. [Contratos backend](./integration/backend-contracts.md)
13. [Guia de implementacion backend](./backend/implementation-guide.md)
14. [Modelo de datos inicial](./backend/data-model.md)
15. [Flujos transaccionales](./backend/transaction-flows.md)
16. [Matriz de permisos](./backend/permissions-matrix.md)
17. [Decisiones abiertas](./product/open-questions.md)
18. [Handoff del MVP](./handoff/mvp-handoff.md)

## Mapa de documentacion

### Producto
- [Vision del producto](./product/vision.md)
- [PRD del MVP](./product/mvp-prd.md)
- [Alcance y roadmap inicial](./product/scope.md)
- [Roles y perfil de usuario](./product/roles.md)
- [Casos de uso principales](./product/use-cases.md)
- [Decisiones abiertas](./product/open-questions.md)

### Arquitectura
- [Vision general del sistema](./architecture/system-overview.md)
- [Contextos y modulos](./architecture/bounded-contexts.md)

### Dominio
- [Glosario](./domain/glossary.md)
- [Entidades del dominio](./domain/entities.md)
- [Reglas de negocio](./domain/business-rules.md)

### Integracion
- [Alineacion frontend-backend](./integration/frontend-backend-alignment.md)
- [Contratos backend](./integration/backend-contracts.md)

### Backend
- [Guia de implementacion backend](./backend/implementation-guide.md)
- [Modelo de datos inicial](./backend/data-model.md)
- [Flujos transaccionales](./backend/transaction-flows.md)
- [Matriz de permisos](./backend/permissions-matrix.md)

### Handoff
- [Handoff del MVP](./handoff/mvp-handoff.md)

## Estado actual

- El enfoque actual del sistema es `panel administrativo` para pequenos negocios de Guatemala.
- La tienda online del comerciante no forma parte del MVP.
- El sistema es `multi-negocio`.
- El MVP prioriza gestion de productos, variantes, inventario, clientes y un flujo minimo de venta con validacion manual de pago.

## Decisiones abiertas

- Reglas fiscales y legales especificas para Guatemala.
- Que diferencias operativas existiran por categoria de negocio mas alla de ropa, abarrotes y variedades.
- Cuanto del flujo de venta ocurrira desde el panel y cuanto desde canales externos como WhatsApp.
