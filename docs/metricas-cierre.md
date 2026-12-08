# Métricas de cierre del proyecto

Corte: 08/12/2026 (release v1.0.0 del 07/12/2026). Fuentes: Jira, Git y la carpeta `docs/evidencias`.

## Resumen

| Métrica | Valor | Cómo se calculó |
|---|---|---|
| Ítems P0 Hechos / planeados | 10 / 10 | Historias con prioridad Highest en Jira (CFP-9, 10, 11, 12, 13, 14, 15, 16, 17 y 39) en estado Listo / planeadas. Consulta del 08/12/2026 |
| Historias del Sprint 3 entregadas / planeadas | 8 / 8 integradas en develop y en Listo (CFP-9, 13, 14, 18, 19, 20, 21 y 39) | PR #16, #17, #18, #20, #22 y #23 unidos el 06/12; verificadas por Calidad el 07/12 |
| Fuera de alcance acordado | 2 (CFP-22 y CFP-28) | Decisión de Producto con la stakeholder |
| CA verificados con evidencia / total | 13 / 24 aplicables (CA-01 a CA-25 sin CA-16) | CA citados por un caso ejecutado con resultado PASÓ en `docs/evidencias`: CA-04, 06, 12, 13, 17, 18 y 19 (CFP-32, Sprint 2) y CA-10, 21, 22, 23, 24 y 25 (Sprint 3, CP-25 a CP-40). CA-20 no es ejecutable por API. CA-01, 02, 03 y 09 se cubren por regresión (CP-24 y CP-40) sin evidencia individual en el repositorio |
| Sprints ejecutados | 3 de 3, cada uno con versión en `main` | Ver tabla de sprints |
| PR fusionados en total | 31 (28 en develop y 3 en main) | `git log` de develop y main: #1, 2 y 4–32 (el #3 no se fusionó) |
| PR fusionados en main | 3 | #7 (v0.1.0), #14 (v0.2.0) y #30 (v1.0.0) |
| Pruebas automatizadas | 29 pruebas en 7 clases, ejecutadas por el CI en cada PR | `@Test` en `backend/src/test` |
| Casos de prueba manuales | 40 (CP-01 a CP-40) | Matrices de los 3 sprints |
| Comentarios de seguimiento en Jira | 51 (ver tabla por rol) | Comentarios de avance, compromiso, cierre y auditoría por integrante. Los dailies hablados no quedan en Jira |

## Sprints

| Sprint | Fechas | Objetivo | Versión | ¿Cumplió? |
|---|---|---|---|---|
| 1 | hasta 01/11/2026 | Registrar gastos en categorías fijas, con base de datos y CI | v0.1.0 | Sí |
| 2 | 05/11 – 24/11/2026 | Presupuesto mensual, porcentaje y alertas 70/80/90 % | v0.2.0 | Sí (20/20 verificaciones; CP-20 no ejecutable por API) |
| 3 | 24/11 – 08/12/2026 | Cerrar el MVP: usuarios, ingresos, movimientos, presupuesto y alerta por categoría y Dashboard como API | v1.0.0 | Sí (8/8 historias integradas y verificadas; CP-25 a CP-40: 16 casos PASÓ, 52 verificaciones, 0 fallidas) |

## Seguimiento en Jira por rol

| Rol | Integrante | Comentarios de seguimiento |
|---|---|---|
| Producto | Luis Eduardo García Vázquez | 34 |
| Backend | Yahir Alfredo Hernández Flórez | 2 |
| Datos | Luis Fernando Salazar Grillo | 6 |
| Calidad | Santiago Triana Carvajal | 5 |
| Integración | Martín Pardo Aguilar | 4 |

Nota: la calidad se evaluó sobre `develop` en el commit `d0b9234`. Después se unieron los PR #26 (montoLimite entero) y #27 (credenciales en cada petición), registrados como seguimiento en el acta.
