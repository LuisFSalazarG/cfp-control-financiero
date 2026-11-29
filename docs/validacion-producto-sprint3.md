# Validación de Producto — Sprint 3

**Responsable:** Luis Eduardo García Vázquez
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP
**Fecha de preparación:** 26/11/2026
**Estado:** pendiente de implementación y ejecución funcional

## Alcance de la validación

La validación se realizará contra los criterios definidos en
[criterios-aceptacion-sprint3.md](criterios-aceptacion-sprint3.md) y los
contratos de [contrato-sprint3.md](contrato-sprint3.md).

No se marca ninguna historia como verificada mientras su endpoint no esté
implementado y probado. El estado actual no constituye aprobación funcional.

## Matriz de validación

| Historia | Criterio | Validación principal | Estado actual |
|---|---|---|---|
| CFP-9 | CA-21 | Registro `201`, no exposición de contraseña y rechazo de duplicados | En rama `feature/CFP-9-registro-usuario`, sin PR; revisión estática con 2 diferencias (ver abajo) |
| CFP-13 | CA-22 / CA-11 | Registro de ingreso `201` y validaciones | Pendiente de implementación |
| CFP-14 | CA-23 / CA-07 | Ingresos + gastos, rango inclusivo y aislamiento | Pendiente de implementación |
| CFP-39 | CA-25 | Límite por categoría y cálculo del porcentaje | Pendiente de implementación |
| CFP-18 | CA-25 / CA-05 | Alerta al 70 % con sugerencia y sin duplicados | En rama `feature/CFP-18-alerta-categoria`, sin PR; revisión estática con 3 diferencias (ver abajo); depende de CFP-39 |
| CFP-19 | CA-24 / CA-08 | Ingresos, egresos y diferencia exactos por rango | Pendiente de implementación |
| CFP-20 | CA-24 / CA-14 | Monto y porcentaje por categoría | Pendiente de implementación |
| CFP-21 | CA-24 / CA-15 | Filtro de fechas en ambas consultas del Dashboard | Pendiente de implementación |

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
