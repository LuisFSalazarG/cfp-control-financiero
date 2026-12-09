# Validación de Producto — Sprint 3

**Responsable:** Luis Eduardo García Vázquez
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP
**Fecha de preparación:** 26/11/2026
**Última actualización:** 08/12/2026
**Estado:** las 8 historias están integradas en `develop` (06/12), cumplen sus criterios por revisión de código y CI en verde, y Calidad las verificó el 07/12 (CP-25 a CP-40: 16 casos PASÓ, 52 verificaciones, 0 fallidas)

## Alcance de la validación

La validación se hizo contra los criterios definidos en
[criterios-aceptacion-sprint3.md](criterios-aceptacion-sprint3.md) y los
contratos de [contrato-sprint3.md](contrato-sprint3.md).

Producto valida leyendo el código de cada PR contra el contrato y comprobando que
el CI (`mvn -B test`) pasa. La ejecución de los endpoints contra una base MySQL
limpia, con evidencia por caso, es responsabilidad de Calidad y queda en
`docs/evidencias/CFP-37/`.

## Matriz de validación

| Historia | Criterio | Validación principal | Estado actual |
|---|---|---|---|
| CFP-9 | CA-21 | Registro `201`, no exposición de contraseña, `GET /api/usuarios/me` y rechazo de duplicados | Integrado con el PR #16 (06/12). Cumple CA-21. |
| CFP-13 | CA-22 / CA-11 | Registro de ingreso `201` y validaciones | Integrado con el PR #22 (06/12). Cumple CA-22 / CA-11. |
| CFP-14 | CA-23 / CA-07 | Ingresos + gastos, rango inclusivo y aislamiento | Integrado con el PR #20 (06/12). Cumple CA-23 / CA-07. |
| CFP-39 | CA-25 | Límite por categoría y cálculo del porcentaje | Integrado con el PR #23 (06/12). Cumple CA-25. |
| CFP-18 | CA-25 / CA-05 | Alerta al 70 % con sugerencia y sin duplicados | Integrado con el PR #17 (06/12). Cumple CA-25 / CA-05. |
| CFP-19 | CA-24 / CA-08 | Ingresos, egresos y diferencia exactos por rango | Integrado con el PR #20 (06/12). Cumple CA-24 (y CA-08). |
| CFP-20 | CA-24 / CA-14 | Monto y porcentaje por categoría | Integrado con el PR #20 (06/12). Cumple CA-24 (y CA-14). |
| CFP-21 | CA-24 / CA-15 | Filtro de fechas en ambas consultas del Dashboard | Integrado con el PR #20 (06/12). Cumple CA-24 (y CA-15). |

Casos de Calidad que cubren cada historia (ver [matriz-pruebas-sprint3.md](matriz-pruebas-sprint3.md)):
CFP-9 → CP-25 a CP-28; CFP-13 → CP-29 y CP-30; CFP-14 → CP-31 y CP-32;
CFP-19 → CP-33; CFP-20 → CP-34; CFP-39 → CP-35 y CP-36; CFP-18 → CP-37.
Los casos CP-38 (acceso sin autenticación), CP-39 (aislamiento entre usuarios) y
CP-40 (regresión de los Sprints 1 y 2) son transversales a todas las historias.

## Integración en `develop` (06/12/2026)

| PR | Historia | Commit en `develop` | CI |
|---|---|---|---|
| #23 | CFP-39 | `3165807` | Verde (CI #71) |
| #18 | CFP-35 | `c5dae0f` | Verde (CI #73) |
| #16 | CFP-9 | `61ceea9` | Verde (CI #75) |
| #17 | CFP-18 | `8d58af7` | Verde (CI #77) |
| #20 | CFP-14, 19, 20 y 21 | `6eb55e1` | Verde (CI #79) |
| #22 | CFP-13 | `7654f90` | Verde (CI #81) |
| #21 | CFP-37 | `d0b9234` | Verde (CI #83) |

El PR #19 (CFP-34, Producto) se unió el 04/12 (`5ac2ffa`).

## Diferencias encontradas por Producto

Producto revisó el código de los PR contra el contrato y encontró 5 diferencias
en CFP-9 y CFP-18 (revisión del 27/11 y seguimiento del 04/12). Todas están cerradas.

| # | Diferencia con el contrato | Criterio | Estado | Evidencia |
|---|---|---|---|---|
| 1 | La respuesta `201` de `POST /api/usuarios` devolvía solo `id` y `correo` | CA-21 | Cerrada | Commit `167c553` (PR #16): devuelve `id`, `nombreCompleto`, `correo`, `cedula` y `telefono` |
| 2 | Faltaba `GET /api/usuarios/me` | CA-21 | Cerrada | Commit `167c553` (PR #16): endpoint con prueba (`401` sin sesión, `200` con los 5 campos) |
| 3 | La alerta solo salía en la respuesta de `POST /api/gastos`, no en `GET /api/presupuestos/alertas` | CA-25 | Cerrada | Commit `683d409` (PR #17): la respuesta incluye `alertasActivas` y `categorias`, con prueba |
| 4 | El objeto de alerta no incluía `porcentajeGastado`, `mes`, `anio` ni `fechaCreacion` | CA-25 | Cerrada | Commit `683d409` (PR #17): `AlertaCategoriaDTO` los incluye |
| 5 | Las migraciones `V2_1` y `V2_2` de CFP-18 estaban fuera del modelo de CFP-35 | CFP-35 | Cerrada | Las migraciones `V2_1` y `V2_2` quedaron documentadas en [modelo-datos.md](modelo-datos.md) con el PR #18 de Datos; el orden de ejecución es `schema → V2 → V2_1 → V2_2 → V3` y está en los pasos de ejecución de `docs/modelo-datos.md` |

## Revisión del PR #20 — movimientos y Dashboard

Cumple con CA-23 y CA-24:

- `GET /api/movimientos`, `/api/dashboard/resumen` y `/api/dashboard/categorias`
  devuelven los campos del contrato.
- Rango inclusivo (`BETWEEN`), `desde` y `hasta` juntos, mes actual si se omiten,
  `400` si falta uno, si el formato es inválido o si `desde` es posterior a `hasta`.
- Totales de ingresos, egresos y diferencia calculados en el servidor; montos enteros (`BIGINT`).
- Aislamiento por usuario autenticado y `401` sin sesión.
- Sin egresos, los porcentajes son `0`, no `NaN`.
- Las pruebas cubren extremos del rango, otra cuenta, rangos inválidos y sesión.

Observaciones de la revisión:

1. **Dependencia con el PR #18** (la vista `v_movimiento`): resuelta, el #18 se
   unió antes que el #20.
2. **`gasto_fijo`** (CFP-22, fuera del sprint): resuelta, la tabla ya no está en `develop`.
3. Menor, sin bloqueo: el mes por defecto usa `YearMonth.now()` sin zona, mientras el
   resto del proyecto usa `America/Bogota`. Solo afectaría las últimas horas del mes
   si el servidor no está en esa zona. Queda en el backlog.

## Revisión de CFP-13 y CFP-39

- **CFP-13 (PR #22):** `POST /api/ingresos` exige monto entero positivo y fecha válida,
  admite nota de hasta 200 caracteres y responde `201` con `id`, `tipo`, `monto`, `fecha`,
  `nota` y `fechaRegistro`. `GET /api/ingresos` filtra por rango, usa el mes actual si se
  omite y responde `400` si el rango está incompleto. Aislamiento por usuario y `401` sin sesión.
- **CFP-39 (PR #23):** `POST /api/presupuestos/categorias` define o actualiza el límite del
  mes actual (entero positivo, `400` si no lo es, `422` si la categoría no existe),
  conserva la fila y la marca de alerta de CFP-18 al editar el límite, y responde con
  `categoria`, `mes`, `anio`, `montoLimite`, `gastado` y `porcentajeGastado`.
  `GET /api/presupuestos/categorias` lista los límites del usuario en el mes.

## Regresión técnica verificada

- **CI de `develop` (06/12):** el workflow `CI` (`mvn -B test` con Java 21) concluyó con
  éxito en los 7 merges del Sprint 3 (ejecuciones #71 a #83).
- **Última regresión local de Producto:** 26/11/2026, 19 pruebas, 0 fallos, 0 errores
  y 0 omitidas (`GastoIntegrationTest` y `PresupuestoControllerTest`).
- **Alcance:** Producto no ejecutó los endpoints nuevos contra MySQL; eso lo hace Calidad.

## Condiciones para aprobar

- [x] Las ocho historias están integradas en `develop` con CI en verde (06/12).
- [x] Los resultados coinciden con los contratos y los criterios de aceptación (revisión de código de Producto).
- [x] Las 5 diferencias encontradas por Producto están cerradas.
- [x] El PR de CFP-34 fue revisado y aprobado (#19, unido el 04/12).
- [x] QA ejecutó los casos CP-25 a CP-40 con evidencia en [docs/evidencias](evidencias/README.md) (07/12).
- [x] Los totales y el aislamiento entre usuarios se verificaron (CP-31 a CP-34 y CP-39, resultado PASÓ).
- [x] No quedan defectos críticos o altos abiertos (sin reportes en la ejecución de Calidad).
- [ ] El acta de revisión fue firmada por el equipo.

## Evidencias

La ejecución funcional de Calidad quedó en [docs/evidencias](evidencias/README.md):
capturas por caso, el resumen de resultados y la exportación de Postman
(`resultados-cp25-cp40.json`). Se evaluó `develop` en el commit `d0b9234`; los PR
#26 (`montoLimite` entero) y #27 (credenciales en cada petición) se unieron después
y quedan como seguimiento en el [acta de cierre](acta-revision-sprint3.md).
