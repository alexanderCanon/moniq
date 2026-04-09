Quiero que construyas el backend MVP de MoniQ en este repo usando Java + Spring Boot, tomando la carpeta docs como fuente de verdad del negocio.

Git, crea una nueva rama para trabajar

Debes implementar el backend con estas decisiones tecnicas obligatorias:
- Spring Boot
- PostgreSQL
- Flyway para migraciones
- Spring Security
- Spring Boot Actuator
- Swagger / OpenAPI para documentar controllers
- Arquitectura Hexagonal
- Modular monolith, no microservices
- Tests automatizados
- Codigo en ingles y bien documentado

Antes de escribir codigo, lee obligatoriamente estos archivos y usalos como contrato principal:

- D:\Users\alexaver\Proyectos\MoniQ\docs\README.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\handoff\mvp-handoff.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\product\vision.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\product\mvp-prd.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\product\scope.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\product\roles.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\product\use-cases.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\architecture\system-overview.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\architecture\bounded-contexts.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\domain\glossary.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\domain\entities.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\domain\business-rules.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\integration\backend-contracts.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\integration\frontend-backend-alignment.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\backend\implementation-guide.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\backend\data-model.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\backend\transaction-flows.md
- D:\Users\alexaver\Proyectos\MoniQ\docs\backend\permissions-matrix.md

Objetivo:
Dejar implementado el backend inicial del MVP para que un frontend senior pueda integrarse sin ambiguedad y para que el negocio central de MoniQ exista de forma consistente, segura y observable.

Contexto del producto:
- MoniQ es un panel administrativo interno para pequenos negocios de Guatemala.
- El sistema es multi-negocio por workspace.
- El MVP no incluye tienda online publica.
- Los segmentos iniciales son ropa, abarrotes y variedades.
- MoniQ es la fuente principal de verdad del negocio.

Reglas de negocio no negociables:
- El inventario se controla por variante.
- La venta puede originarse desde admin o desde un origen externo como WhatsApp.
- La revision de pago es manual.
- El inventario solo se descuenta al aprobar pago.
- Las acciones sensibles deben ser auditables.
- El backend es la autoridad sobre estados, permisos y reglas criticas.
- No inventes funcionalidad fuera del alcance del MVP.

Arquitectura requerida:
- Usa Arquitectura Hexagonal real, no solo nombres de carpetas.
- El dominio no debe depender de framework.
- Los casos de uso deben vivir en application.
- Los adapters de entrada pueden ser REST controllers.
- Los adapters de salida pueden incluir JPA repositories, seguridad, persistence y cualquier integracion tecnica.
- Mantener separacion clara entre domain, application y adapters.
- Organiza el proyecto como modular monolith alineado a bounded contexts.

Quiero que estructures el backend al menos por estos modulos logicos:
- workspace
- identity
- catalog
- inventory
- customers
- sales
- paymentreview
- dashboard
- audit

Quiero que cada modulo mantenga la siguiente idea:
- `domain`: entidades, value objects, domain services si hacen falta, reglas puras
- `application`: use cases, command/query models, ports
- `adapters.in.web`: controllers REST
- `adapters.out.persistence`: entities JPA, repositories, mappers, adapters de salida
- `adapters.in.security` o configuracion equivalente cuando aplique

Alcance minimo que debes implementar:
1. Scaffold completo del proyecto Spring Boot.
2. Configuracion base del proyecto y estructura hexagonal por modulos.
3. PostgreSQL + Flyway con migraciones iniciales.
4. Modelo de datos inicial alineado a docs/backend/data-model.md.
5. Entidades, puertos, adapters y casos de uso.
6. Seguridad base alineada con roles owner/admin.
7. CRUD de:
   - products
   - product variants
   - customers
8. Registro de sales y sale items.
9. Registro y consulta de payment review.
10. Caso de uso critico approve payment, con transaccion completa.
11. Inventory movements generados por ajustes manuales y por sale approved.
12. Audit logs para acciones sensibles.
13. Dashboard basico con endpoint inicial de summary.
14. Controllers documentados con Swagger / OpenAPI.
15. Actuator habilitado con endpoints utiles para salud y observabilidad.
16. Manejo de errores consistente con el envelope documentado.
17. Seed o datos de ejemplo si facilitan pruebas locales.
18. README tecnico del backend con instrucciones de arranque local.

Caso de uso critico que debes implementar correctamente:
approve payment

Este caso de uso debe ser atomico y cumplir exactamente esto:
1. Validar que la venta existe.
2. Validar que la venta esta en estado pending.
3. Validar que existe payment review en pending_review.
4. Marcar payment review como approved.
5. Actualizar reviewed_by y reviewed_at.
6. Actualizar la sale a estado paid.
7. Registrar approved_at.
8. Descontar inventario por cada sale item.
9. Registrar inventory movements por cada descuento.
10. Registrar audit log.
11. Si falla cualquier paso, revertir toda la operacion.

Documentacion y observabilidad obligatorias:
- Swagger / OpenAPI debe documentar los controllers principales del MVP.
- Cada endpoint debe tener request y response claros.
- Mantener coherencia con docs/integration/backend-contracts.md.
- Actuator debe exponer al menos health e info.
- Si agregas configuraciones utiles de metrics o readiness, mejor.
- Agrega ejemplos de uso donde sea razonable.

Seguridad obligatoria:
- Spring Security base con roles owner/admin.
- Define una estrategia simple y razonable para el MVP.
- No sobre-ingenierizar auth si no es necesario, pero deja base limpia y extensible.
- Las acciones sensibles deben estar protegidas.
- El modelo debe respetar aislamiento por workspace.

Persistencia y consistencia:
- Usa transacciones donde corresponda.
- Asegura integridad en approve payment.
- Valida limites de workspace en operaciones sensibles.
- No permitas que frontend pueda forzar transiciones invalidas.

No debes implementar aun:
- tienda publica
- integraciones externas
- logica fiscal avanzada
- multiples almacenes
- couriers
- estadisticas avanzadas
- promociones complejas
- microservices

Stack sugerido, salvo que el repo ya imponga otra cosa:
- Java 21
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- Spring Security
- Validation
- Actuator
- springdoc-openapi
- PostgreSQL driver
- Flyway
- JUnit 5
- Testcontainers si es razonable para pruebas de integracion

Forma de trabajo obligatoria:
- Primero inspecciona la documentacion y el repo.
- Luego resume en pocas lineas tu plan tecnico inicial.
- Despues implementa sin quedarte solo en analisis.
- Si encuentras contradicciones reales en docs, deten el trabajo y reportalas con precision.
- Si algo no esta definido pero no bloquea, toma una decision razonable y dejala documentada.
- Verifica todo lo posible con tests.
- Prioriza pruebas para:
  - approve payment
  - inventory consistency
  - permissions
  - workspace isolation

Entregables esperados al final:
- Backend funcional dentro del repo.
- Estructura hexagonal clara y consistente.
- Migraciones listas.
- Endpoints base operativos.
- Swagger / OpenAPI funcionando.
- Actuator funcionando.
- Tests de reglas criticas.
- Documentacion tecnica de arranque.
- Resumen claro de lo implementado, lo no implementado y cualquier decision tomada.

No me des solo un plan. Implementa.
Si vas a desviarte de cualquier decision documentada, primero explicalo y justificalo explicitamente.