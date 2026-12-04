# Validación de Producto — Sprint 3

**Responsable:** Luis Eduardo García Vázquez
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP
**Fecha de preparación:** 26/11/2026
**Última actualización:** 04/12/2026
**Estado:** revisión estática avanzada; pendiente de integración en `develop` y de ejecución funcional

## Alcance de la validación

La validación se realizará contra los criterios definidos en
[criterios-aceptacion-sprint3.md](criterios-aceptacion-sprint3.md) y los
contratos de [contrato-sprint3.md](contrato-sprint3.md).

No se marca ninguna historia como verificada mientras su endpoint no esté
implementado y probado. El estado actual no constituye aprobación funcional.

## Matriz de validación

| Historia | Criterio | Validación principal | Estado actual |
|---|---|---|---|
| CFP-9 | CA-21 | Registro `201`, no exposición de contraseña y rechazo de duplicados | PR #16 aprobado, sin unir. Cumple CA-21 por código (diferencias 1 y 2 corregidas el 01/12). Falta ejecución |
| CFP-13 | CA-22 / CA-11 | Registro de ingreso `201` y validaciones | **Sin código en ninguna rama (04/12).** Bloquea el MVP (P0) |
| CFP-14 | CA-23 / CA-07 | Ingresos + gastos, rango inclusivo y aislamiento | PR #20 pendiente de aprobación. Cumple CA-23 por código; depende de la vista `v_movimiento` del PR #18. Falta ejecución |
| CFP-39 | CA-25 | Límite por categoría y cálculo del porcentaje | **Sin código en ninguna rama (04/12).** Sin él no se pueden crear límites y la alerta de CFP-18 no se dispara |
| CFP-18 | CA-25 / CA-05 | Alerta al 70 % con sugerencia y sin duplicados | PR #17 aprobado, sin unir. Diferencias 3 y 4 corregidas el 01/12; la 5 sigue abierta. Depende de CFP-39 para disparar alertas. Falta ejecución |
| CFP-19 | CA-24 / CA-08 | Ingresos, egresos y diferencia exactos por rango | PR #20 pendiente de aprobación. Cumple CA-24 por código. Falta ejecución |
| CFP-20 | CA-24 / CA-14 | Monto y porcentaje por categoría | PR #20 pendiente de aprobación. Cumple CA-24 por código (0 sin egresos, nunca NaN). Falta ejecución |
| CFP-21 | CA-24 / CA-15 | Filtro de fechas en ambas consultas del Dashboard | Cubierto por el PR #20 (`desde`/`hasta` en ambos endpoints), aunque el PR no lo nombra. Falta ejecución |

## Revisión estática de ramas de Backend — 27/11/2026

Revisión del código en GitHub, sin ejecutar pruebas: Maven Central no fue
accesible desde el entorno de revisión. No constituye validación funcional.

### CFP-9 — `feature/CFP-9-registro-usuario` (290e9a3, 7385be3)

Cumple: `POST /api/usuarios` público, `201`, `400` por campo inválido, `409`
por correo o cédula duplicados, contraseña con BCrypt y nunca en la respuesta.

| # | Diferencia con el contrato | Criterio | Propuesta |
|---|---|---|---|
| 1 | La respuesta `201` devuelve solo `id` y `correo`; el contrato incluye `nombreCompleto`, `cedula` y `telefono`. | CA-21 | Acordar con Backend: alinear la respuesta o ajustar el contrato. Impacto bajo. |
| 2 | No existe `GET /api/usuarios/me`. | CA-21 | Bloqueante para CA-21: implementar antes del PR. |

### CFP-18 — `feature/CFP-18-alerta-categoria` (fe3361a, c6d18cb)

Cumple: alerta al alcanzar o superar el 70 %, mensaje y sugerencia, sin
duplicados por presupuesto mensual, aislamiento por usuario y caso CA-05
($200.000, alerta en $140.000).

| # | Diferencia con el contrato | Criterio | Propuesta |
|---|---|---|---|
| 3 | La alerta solo se devuelve como `alertaCategoria` en la respuesta de `POST /api/gastos`; no se agrega el estado por categoría en `GET /api/presupuestos/alertas`. | CA-25 | Conservar ambas vías: respuesta inmediata + consulta posterior. |
| 4 | El objeto de alerta no incluye `porcentajeGastado`, `mes`, `anio` ni `fechaCreacion`. | CA-25 | Agregar al menos `porcentajeGastado`, que CA-25 exige. |
| 5 | Agrega la migración `db/migraciones/V2_1__alerta_por_categoria.sql` (columna `alerta_70_emitida`) fuera de CFP-35. | CFP-35 | Validar con Datos e incluirla en el modelo de CFP-35. |

**Estado:** ninguna de las dos historias se puede aprobar todavía. Pendiente:
acuerdo con Backend/Datos, PR hacia `develop`, pruebas en verde y casos de QA.

## Actualización de la revisión estática — 04/12/2026

Misma limitación: se leyó el código en GitHub y no se ejecutó (Maven Central no
fue accesible desde el entorno de revisión). No constituye validación funcional.

### Estado de las 5 diferencias de CFP-9 y CFP-18

| # | Diferencia | Estado al 04/12 | Evidencia |
|---|---|---|---|
| 1 | La respuesta `201` devolvía solo `id` y `correo` | Corregida | Commit `167c553`: devuelve `id`, `nombreCompleto`, `correo`, `cedula` y `telefono` |
| 2 | Faltaba `GET /api/usuarios/me` | Corregida | Commit `167c553`: endpoint con prueba (`401` sin sesión, `200` con los 5 campos) |
| 3 | La alerta no se consultaba en `GET /api/presupuestos/alertas` | Corregida | Commit `683d409`: la respuesta incluye `alertasActivas` y `categorias`, con prueba |
| 4 | La alerta no incluía `porcentajeGastado`, `mes`, `anio` ni `fechaCreacion` | Corregida | Commit `683d409`: `AlertaCategoriaDTO` los incluye |
| 5 | Migraciones fuera de CFP-35 | **Abierta** | La rama de CFP-18 trae `V2_1` y `V2_2`; el PR #18 de Datos no las integra. Acordar el orden `schema → V2 → V2_1 → V2_2 → V3` |

### PR #20 — CFP-36 · movimientos y Dashboard (`feature/CFP-36-consultas`, 3f87da5)

Cumple por código con CA-23 y CA-24:

- `GET /api/movimientos`, `/api/dashboard/resumen` y `/api/dashboard/categorias`
  devuelven los campos del contrato.
- Rango inclusivo (`BETWEEN`), `desde` y `hasta` juntos, mes actual si se omiten,
  `400` si falta uno, si el formato es inválido o si `desde` es posterior a `hasta`.
- Totales de ingresos, egresos y diferencia calculados en el servidor; montos enteros (`BIGINT`).
- Aislamiento por usuario autenticado y `401` sin sesión.
- Sin egresos, los porcentajes son `0`, no `NaN`.
- Las pruebas cubren extremos del rango, otra cuenta, rangos inválidos y sesión.

Observaciones:

1. **Dependencia (importante):** consulta la vista `v_movimiento`, que existe solo en el PR #18.
   En MySQL falla si el #18 no está aplicado; en CI pasa porque la prueba crea su propia vista.
   Unir el #18 antes que el #20.
2. El PR #18 todavía trae la versión con `gasto_fijo` (CFP-22, fuera del sprint) y está sin aprobar.
3. Menor: el mes por defecto usa `YearMonth.now()` sin zona; el resto del proyecto usa
   `America/Bogota`. Solo afectaría las últimas horas del mes si el servidor no está en esa zona.
4. El título del PR no menciona CFP-21, que sí queda cubierto.

### Historias sin código al 04/12

- **CFP-13:** no existe `POST /api/ingresos` ni `GET /api/ingresos` en ninguna rama.
- **CFP-39:** no existe `POST/GET /api/presupuestos/categorias` en ninguna rama.

Mientras no existan, no se puede validar CA-22 ni la parte de CA-25 que crea límites,
y los movimientos y el resumen no tendrán ingresos reales registrados por la API.

## Regresión técnica verificada

- **Fecha:** 26/11/2026.
- **Comando:** `mvn -q test` en `backend/`.
- **Resultado:** 19 pruebas ejecutadas, 0 fallos, 0 errores y 0 omitidas.
- **Detalle:** 17 pruebas de `GastoIntegrationTest` y 2 de `PresupuestoControllerTest`.
- **Alcance:** esta ejecución confirma la regresión del código existente; no
  prueba los endpoints nuevos del Sprint 3.

## Condiciones para aprobar

- [ ] Los ocho criterios/historias fueron ejecutados contra la API.
- [ ] Los resultados coinciden con los contratos y los criterios de aceptación.
- [ ] Los totales se verificaron manualmente contra los movimientos registrados.
- [ ] Se verificó aislamiento entre usuarios.
- [ ] QA ejecutó los casos CP-25 a CP-40.
- [ ] No quedan defectos críticos o altos abiertos.
- [ ] El PR de CFP-34 fue revisado y aprobado.
- [ ] La acta de revisión fue firmada por el equipo.

## Evidencias pendientes

Registrar aquí, por historia, la fecha de ejecución, el resultado, el enlace al
PR y la ubicación de las evidencias de QA en `docs/evidencias/CFP-37/`.
