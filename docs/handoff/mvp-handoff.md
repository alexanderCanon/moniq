# Handoff del MVP

## Objetivo

Este documento indica como debe usarse la carpeta `docs` durante el MVP y cuando puede considerarse suficientemente lista para iniciar implementacion coordinada.

## Lectura recomendada para backend senior

1. [README](../README.md)
2. [Vision del producto](../product/vision.md)
3. [PRD del MVP](../product/mvp-prd.md)
4. [Entidades del dominio](../domain/entities.md)
5. [Reglas de negocio](../domain/business-rules.md)
6. [Contextos y modulos](../architecture/bounded-contexts.md)
7. [Contratos backend](../integration/backend-contracts.md)
8. [Guia de implementacion backend](../backend/implementation-guide.md)
9. [Modelo de datos inicial](../backend/data-model.md)
10. [Flujos transaccionales](../backend/transaction-flows.md)
11. [Matriz de permisos](../backend/permissions-matrix.md)
12. [Alineacion frontend-backend](../integration/frontend-backend-alignment.md)

## Lectura recomendada para frontend senior

1. [README](../README.md)
2. [Vision del producto](../product/vision.md)
3. [PRD del MVP](../product/mvp-prd.md)
4. [Casos de uso principales](../product/use-cases.md)
5. [Glosario](../domain/glossary.md)
6. [Entidades del dominio](../domain/entities.md)
7. [Alineacion frontend-backend](../integration/frontend-backend-alignment.md)
8. [Contratos backend](../integration/backend-contracts.md)

## Decisiones ya cerradas

- MoniQ es un panel administrativo interno.
- El sistema es multi-negocio.
- El MVP no incluye tienda publica.
- El foco inicial esta en ropa, abarrotes y variedades.
- El inventario se lleva por variante.
- El pago se revisa manualmente.
- El inventario solo se afecta tras aprobar pago.
- El sistema debe operar bien en movil.

## Decisiones aun abiertas

- Regimen fiscal y documental.
- Alcance exacto de PDFs.
- Permisos exactos entre `owner` y `admin`.
- Criterio exacto para considerar una venta atrasada.
- Diferencias funcionales profundas por categoria de negocio.

## Criterio de suficiencia de la carpeta docs

La carpeta `docs` se considera suficiente para iniciar el MVP cuando:

1. Backend y frontend entienden el mismo flujo critico.
2. Las entidades y estados principales estan definidos.
3. Las reglas criticas ya no son ambiguas.
4. Los contratos API iniciales ya tienen lenguaje comun.
5. Lo pendiente esta explicitamente marcado como decision abierta.

## Estado actual

Con la documentacion actual, la carpeta esta lista para que ambos seniors inicien el MVP.

La carpeta no esta cerrada definitivamente. Sigue siendo un artefacto vivo y debe actualizarse cuando cambien reglas de negocio o contratos.
