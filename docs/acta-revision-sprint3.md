# Acta de cierre — Sprint 3 y MVP v1.0.0

**Proyecto:** Control Financiero Personal — MVP
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP (24/11 – 08/12/2026)
**Versión entregada:** v1.0.0 (07/12/2026)
**Estado del acta:** completa en contenido; asistencia y firmas pendientes de registro por el equipo
**Fecha de la revisión:** 08/12/2026

## Asistentes

La asistencia se marca durante la revisión. No se da por registrada hasta entonces.

| Integrante | Rol | Asistencia |
|---|---|---|
| Luis Eduardo García Vázquez | Producto | Pendiente |
| Yahir Alfredo Hernández Flórez | Backend | Pendiente |
| Luis Fernando Salazar Grillo | Datos | Pendiente |
| Santiago Triana Carvajal | Calidad | Pendiente |
| Martín Pardo Aguilar | Integración | Pendiente |

## Alcance revisado

El Sprint 3 entrega exclusivamente backend. No se construyen gráficas ni
interfaz (ver [ADR-001](adr/ADR-001-api-rest-sin-frontend.md)). CFP-22 y CFP-28
permanecen fuera del sprint y en el backlog.

## Orden del día

1. Confirmación del alcance acordado con la stakeholder.
2. Revisión de criterios CA-21 a CA-25 y criterios previos relacionados.
3. Revisión del contrato REST y ejemplos.
4. Demo según [guion-demo-sprint3.md](guion-demo-sprint3.md).
5. Revisión de resultados de QA y evidencias.
6. Revisión de defectos abiertos.
7. Confirmación de CI, PR aprobados y release v1.0.0.
8. Decisiones, pendientes y firmas.

## Qué se entregó

- **Release v1.0.0** del 07/12/2026: API REST con usuarios, ingresos, gastos,
  movimientos por rango de fechas, presupuesto mensual y por categoría, alertas
  con sugerencia y Dashboard. Detalle en [release-notes-v1.0.0.md](release-notes-v1.0.0.md).
- **Ocho historias del Sprint 3** integradas en `develop` el 06/12 con la
  integración continua en verde, y en estado Listo en Jira.
- **Calidad (CFP-37):** el 07/12 se ejecutaron los casos CP-25 a CP-40 contra
  MySQL 8: 16 casos con resultado PASÓ, 52 verificaciones, 0 fallidas. Evidencia
  en [docs/evidencias](evidencias/README.md).
- **Producto (CFP-34):** criterios CA-21 a CA-25, contrato REST, guion de la demo
  y [validación de Producto](validacion-producto-sprint3.md).

## Historias para revisión

| Historia | Criterio principal | PR | Casos de Calidad | Resultado | Observaciones |
|---|---|---|---|---|---|
| CFP-9 | CA-21 | #16 | CP-25 a CP-28 | Verificada | Registro, validaciones, duplicados y `/me` |
| CFP-13 | CA-22 / CA-11 | #22 | CP-29 y CP-30 | Verificada | Ingreso válido y rechazo de monto o fecha inválidos |
| CFP-14 | CA-23 / CA-07 | #20 | CP-31 y CP-32 | Verificada | Rango válido y rango invertido |
| CFP-39 | CA-25 | #23 | CP-35 y CP-36 | Verificada | Calidad pide revisar el formato entero de `montoLimite`; se corrigió en el PR #26 |
| CFP-18 | CA-25 / CA-05 | #17 | CP-37 | Verificada | Alerta al 70 % con sugerencia y sin duplicados |
| CFP-19 | CA-24 / CA-08 | #20 | CP-33 | Verificada | Ingresos, egresos y diferencia |
| CFP-20 | CA-24 / CA-14 | #20 | CP-34 | Verificada | Monto y porcentaje por categoría |
| CFP-21 | CA-24 / CA-15 | #20 | CP-31 a CP-34 | Verificada | Filtro de fechas en movimientos y Dashboard |

Casos transversales: CP-38 (acceso sin autenticación), CP-39 (aislamiento entre
usuarios) y CP-40 (regresión de los Sprints 1 y 2) pasaron.

## Qué quedó fuera

| Ítem | Motivo | Dónde queda |
|---|---|---|
| CFP-22 — Gastos fijos mensuales (RF-06, CA-16) | Salió del Sprint 3 por tiempo | [backlog-pendiente.md](backlog-pendiente.md), prioridad P1 |
| CFP-28 — Corregir o eliminar un gasto (RF-15) | Fuera del alcance del MVP | [backlog-pendiente.md](backlog-pendiente.md), prioridad P1 |
| Frontend y gráficas del Dashboard | El MVP se entrega como API | [backlog-pendiente.md](backlog-pendiente.md), prioridad P1 |
| CA-20 — reinicio mensual de alertas | No se puede ejecutar por API sin cambiar la fecha del sistema | Problema conocido de la release; prueba con reloj simulado en el backlog |

## Defectos abiertos

Calidad no reportó defectos críticos ni altos en la ejecución del 07/12. Los
problemas conocidos de la release (CA-20 y migraciones manuales con CI en H2)
están en [release-notes-v1.0.0.md](release-notes-v1.0.0.md) y en el backlog.

## Decisiones

1. El MVP se entrega como API REST sin interfaz gráfica ([ADR-001](adr/ADR-001-api-rest-sin-frontend.md)).
2. CFP-22 y CFP-28 pasan al backlog y no forman parte de la v1.0.0.
3. La integración final a `develop` el 06/12 la ejecutó Luis Fernando Salazar,
   con la autorización del docente, en el orden que respeta las dependencias
   entre PR (#23, #18, #16, #17, #20, #22 y #21).
4. La release v1.0.0 se publica desde `main` con el PR #30.

## Compromisos y pendientes

| Pendiente | Responsable | Fecha compromiso |
|---|---|---|
| Crear y publicar la etiqueta `v1.0.0` en GitHub (hoy `main` ya contiene la release y el repositorio solo muestra v0.1.0 y v0.2.0) | Integración | 08/12/2026 |
| Repetir CP-35 y CP-38 sobre `develop` actual, que incluye los PR #26 y #27 posteriores a la ejecución del 07/12 | Calidad | Por confirmar en la revisión |
| Cerrar las tareas de rol del Sprint 3 (CFP-35, CFP-36, CFP-37 y CFP-38) antes de completar el sprint | Datos, Backend, Calidad e Integración | 08/12/2026 |
| Llevar a la sustentación el paquete en la carpeta "Sustentación final" (enlaces, notas de la versión, acta y video) | Producto | 08/12/2026 |
| Continuar con el backlog priorizado después de la v1.0.0 | Equipo que continúe el producto | Después de la sustentación |

## Aprobación

El acta solo se considera aprobada cuando el equipo registre su conformidad. Las
historias están verificadas por Calidad y no hay defectos críticos o altos
abiertos; falta la conformidad de cada integrante.

| Integrante | Decisión | Fecha / firma |
|---|---|---|
| Luis Eduardo García Vázquez | Pendiente | |
| Yahir Alfredo Hernández Flórez | Pendiente | |
| Luis Fernando Salazar Grillo | Pendiente | |
| Santiago Triana Carvajal | Pendiente | |
| Martín Pardo Aguilar | Pendiente | |
