# Métricas de cierre del proyecto

Corte: [fecha de la release v1.0.0]. Fuentes: Jira, Git y la carpeta `docs/evidencias`.

## Resumen

| Métrica | Valor | Cómo se calculó |
|---|---|---|
| Ítems P0 Hechos / planeados | [x / y — completar desde Jira] | Ítems P0 del backlog en estado Listo / ítems P0 planeados |
| Historias del Sprint 3 entregadas / planeadas | 8 / 8 integradas en develop (CFP-9, 13, 14, 18, 19, 20, 21 y 39) | PR #16, #17, #18, #20, #22 y #23 unidos el 06/12 |
| Fuera de alcance acordado | 2 (CFP-22 y CFP-28) | Decisión de Producto con la stakeholder |
| CA verificados con evidencia / total | [completar cuando Calidad suba CP-25 a CP-40] / 24 aplicables (CA-01 a CA-25 sin CA-16) | Criterios con caso de prueba ejecutado y evidencia en `docs/evidencias` |
| Sprints ejecutados | 3 de 3, cada uno con versión en `main` | Ver tabla de sprints |
| PR fusionados en develop | 20 | `git log develop` (#1, 2, 4, 5, 6, 8–13, 15–23) |
| PR fusionados en main | 2 + el de la release v1.0.0 | #7 (v0.1.0), #14 (v0.2.0) y el PR de v1.0.0 |
| Pruebas automatizadas | 29 pruebas en 7 clases, ejecutadas por el CI en cada PR | `@Test` en `backend/src/test` |
| Casos de prueba manuales | 40 (CP-01 a CP-40) | Matrices de los 3 sprints |
| Dailies registradas por rol | [completar desde Jira] | Comentarios de daily en Jira por integrante |

## Sprints

| Sprint | Fechas | Objetivo | Versión | ¿Cumplió? |
|---|---|---|---|---|
| 1 | hasta 01/11/2026 | Registrar gastos en categorías fijas, con base de datos y CI | v0.1.0 | Sí |
| 2 | 05/11 – 24/11/2026 | Presupuesto mensual, porcentaje y alertas 70/80/90 % | v0.2.0 | Sí (20/20 verificaciones; CP-20 no ejecutable por API) |
| 3 | 24/11 – 08/12/2026 | Cerrar el MVP: usuarios, ingresos, movimientos, presupuesto y alerta por categoría y Dashboard como API | v1.0.0 | [Sí / Parcial, según resultados de CP-25 a CP-40] |

## Dailies por rol

| Rol | Integrante | Dailies registradas |
|---|---|---|
| Producto | Luis Eduardo García Vázquez | [completar] |
| Backend | Yahir Alfredo Hernández Flórez | [completar] |
| Datos | Luis Fernando Salazar Grillo | [completar] |
| Calidad | Santiago Triana Carvajal | [completar] |
| Integración | Martín Pardo Aguilar | [completar] |
