Quiero que implementes el frontend MVP de MoniQ en este repo, integrándolo contra el backend real que ya existe y ya debe considerarse la fuente de verdad del sistema.

Trabaja en:
`D:\Users\alexaver\Proyectos\MoniQ`

Antes de escribir código, inspecciona obligatoriamente el frontend actual y úsalo como base real, no reinventes el proyecto:

- `D:\Users\alexaver\Proyectos\MoniQ\src\app`
- `D:\Users\alexaver\Proyectos\MoniQ\src\pages`
- `D:\Users\alexaver\Proyectos\MoniQ\src\services`
- `D:\Users\alexaver\Proyectos\MoniQ\src\lib`
- `D:\Users\alexaver\Proyectos\MoniQ\src\contracts`
- `D:\Users\alexaver\Proyectos\MoniQ\src\config`
- `D:\Users\alexaver\Proyectos\MoniQ\package.json`
- `D:\Users\alexaver\Proyectos\MoniQ\vite.config.js`

Lee también obligatoriamente estos documentos y trátalos como contrato funcional principal:

- `D:\Users\alexaver\Proyectos\MoniQ\docs\README.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\handoff\mvp-handoff.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\product\vision.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\product\mvp-prd.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\product\scope.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\product\roles.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\product\use-cases.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\integration\backend-contracts.md`
- `D:\Users\alexaver\Proyectos\MoniQ\docs\integration\frontend-backend-alignment.md`
- `D:\Users\alexaver\Proyectos\MoniQ\apps\api\README.md`

Objetivo:
Dejar el frontend MVP realmente funcional contra la API real, sin mocks innecesarios, con UX mobile-first, y con el flujo principal del negocio navegable de punta a punta.

Contexto importante:
- El backend ya existe en `apps/api`.
- El backend es la autoridad de negocio para estados, permisos, validaciones críticas y transiciones.
- El frontend debe consumir el envelope real del backend.
- El entorno dev ya corre con Docker Compose.
- MoniQ es un panel administrativo interno, no tienda pública.
- El MVP es multi-workspace, pero el frontend no debe inventar selector complejo si no existe.
- El sistema debe poder probarse operativamente desde móvil.

Reglas obligatorias:
- No inventes funcionalidad fuera del MVP.
- No dupliques lógica crítica del backend en frontend.
- No asumas contratos distintos a los reales.
- Si encuentras contradicciones reales entre docs y backend, detente y repórtalas con precisión.
- Si algo no está definido pero no bloquea, toma una decisión razonable y déjala documentada.
- Primero inspecciona, luego resume en pocas líneas el plan técnico inicial y después implementa.
- No me des solo un plan. Implementa.
- Si hace falta ajustar código existente del frontend, hazlo sin miedo, pero mantén coherencia con el proyecto actual.
- Necesito código en inglés y bien documentado.

Alcance mínimo que debes implementar:
1. Conectar el frontend al backend real usando `VITE_API_BASE_URL`.
2. Revisar y corregir `services`, `contracts`, cliente HTTP y mapeos para alinearlos con el backend real.
3. Manejar correctamente el envelope de éxito/error:
   - `data`
   - `meta`
   - `error`
4. Implementar estados claros de:
   - loading
   - error
   - empty
   - success
5. Dejar funcionales estas vistas del MVP:
   - overview/dashboard summary
   - products list
   - create/edit product
   - product variants list
   - create/edit variant
   - customers list
   - create/edit customer
   - sales list
   - sale detail
   - create sale
   - register payment review
   - approve payment
   - settings/profile
6. El flujo crítico debe poder probarse visualmente:
   - crear producto y variante
   - crear cliente
   - crear venta
   - registrar payment review
   - aprobar pago
   - ver reflejado el cambio en dashboard o estado de venta
7. Mostrar feedback claro de errores de backend al usuario.
8. Mantener diseño mobile-first real, no solo responsive superficial.
9. Mantener coherencia visual con el frontend actual, pero si está muy vacío, complétalo con criterio serio de producto.
10. No romper el entorno docker dev existente.

Pautas de implementación:
- Reutiliza el layout, router y estructura existente si ya sirven.
- Si hay placeholders o páginas vacías, conviértelas en pantallas reales.
- Centraliza el consumo de API para no dispersar fetches.
- Evita acoplar formularios y tablas directamente a detalles internos del backend.
- Mantén componentes suficientemente reutilizables sin sobre-ingenierizar.
- Si necesitas crear utilidades para forms, errors, request states o normalización del envelope, hazlo limpio.
- Si detectas que el frontend actual usa nombres incorrectos como `orders` para una pantalla que realmente opera sobre `sales`, corrígelo con criterio y coherencia.
- Si necesitas seeds existentes del backend para probar el flujo, aprovéchalos.
- Prioriza UX operativa clara sobre efectos visuales innecesarios.

Verificación obligatoria:
- Probar contra el stack real levantado en Docker dev.
- Validar que el frontend realmente llama a la API real.
- Verificar al menos:
  - dashboard carga
  - products carga y permite alta/edición
  - customers carga y permite alta/edición
  - sales permite alta
  - payment review se registra
  - approve payment funciona y actualiza la UI
- Si algo del backend impide una parte del flujo, identifícalo exactamente y sigue con lo demás.

Entregables esperados:
- Frontend funcional integrado contra backend real.
- Flujo principal del MVP navegable.
- Manejo consistente del envelope backend.
- UX razonable para móvil.
- Resumen final claro de:
  - qué implementaste
  - qué quedó pendiente
  - qué decisiones tomaste
  - qué limitaciones encontraste
