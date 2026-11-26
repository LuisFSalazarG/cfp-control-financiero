# Criterios de aceptación — Sprint 3

**Proyecto:** Control Financiero Personal — MVP  
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP  
**Fecha:** 24/11/2026  
**Alcance:** backend, sin frontend.

Este documento define los criterios nuevos CA-21 a CA-25 y deja la
trazabilidad con los criterios existentes. Los criterios se verifican contra
la API y con usuarios autenticados cuando corresponda.

## Criterios nuevos

### CA-21 — Registrar usuario (CFP-9 / RF-01)

**Dado** que una persona envía nombre completo, correo, cédula, teléfono y
contraseña válidos,  
**cuando** solicita `POST /api/usuarios`,  
**entonces** el sistema crea la cuenta, responde `201 Created` y devuelve los
datos públicos del usuario sin exponer `contrasenaHash`.

Además:

- Si falta un dato obligatorio o el formato es inválido, responde `400 Bad
  Request` y no crea el usuario.
- Si correo o cédula ya existen, responde `409 Conflict` y no duplica datos.
- El registro es el único endpoint de usuario público; la consulta de datos
  propios exige autenticación.

### CA-22 — Registrar ingreso (CFP-13 / RF-02)

**Dado** que el usuario está autenticado y envía un monto mayor que cero,
fecha válida y una nota opcional,  
**cuando** solicita `POST /api/ingresos`,  
**entonces** el ingreso se guarda asociado al usuario y responde `201 Created`
con id, monto, fecha, nota y fecha de registro.

Además:

- Un monto ausente, cero, negativo o no numérico responde `400`.
- Una fecha ausente o inválida responde `400`.
- El ingreso de un usuario no puede ser consultado por otro usuario.

### CA-23 — Consultar movimientos por fechas (CFP-14 / RF-11)

**Dado** que existen ingresos y gastos de un usuario en varias fechas,  
**cuando** solicita `GET /api/movimientos?desde=2026-09-01&hasta=2026-09-30`,  
**entonces** la respuesta incluye únicamente los movimientos del usuario dentro
del intervalo inclusivo, identifica cada movimiento como `INGRESO` o `GASTO` y
devuelve el total del intervalo.

Además:

- `desde` y `hasta` usan formato ISO `AAAA-MM-DD`.
- Si se omite el rango, se consulta el mes actual.
- Si el rango es inválido o `desde` es posterior a `hasta`, responde `400`.
- Nunca se muestran movimientos de otro usuario.

### CA-24 — Consultar datos del Dashboard por rango (CFP-19, CFP-20 y CFP-21)

**Dado** que existen ingresos y gastos del usuario,  
**cuando** solicita los endpoints de Dashboard con un rango válido,  
**entonces**:

1. `GET /api/dashboard/resumen` devuelve ingresos, egresos y diferencia exactos
   para el rango.
2. `GET /api/dashboard/categorias` devuelve el monto y porcentaje de cada
   categoría respecto al total de egresos.
3. Ambos endpoints respetan el rango inclusivo y el usuario autenticado.

Los cálculos deben coincidir con la suma de los movimientos registrados. Este
criterio valida datos para futuras gráficas; no incluye frontend.

### CA-25 — Presupuesto y alerta por categoría (CFP-39 y CFP-18)

**Dado** que el usuario define un límite positivo para una categoría,  
**cuando** el gasto acumulado de esa categoría alcanza o supera el 70 % del
límite,  
**entonces** `GET /api/presupuestos/alertas` devuelve una alerta de esa
categoría con nivel, porcentaje y sugerencia.

Además:

- El límite se guarda por usuario, categoría, mes y año.
- El porcentaje se calcula como `gastoCategoria / limiteCategoria * 100`.
- Antes del 70 % no se genera la alerta.
- La misma alerta no se repite para el mismo usuario, categoría, nivel y mes.
- Las alertas de usuarios distintos permanecen aisladas.

## Revisión de criterios existentes

| Criterio | Historia | Uso en Sprint 3 | Observación |
|---|---|---|---|
| CA-05 | CFP-18 | Sí | Se verifica con el límite creado por CFP-39. |
| CA-07 | CFP-14 | Sí | Se amplía para incluir ingresos y gastos. |
| CA-08 | CFP-19 | Sí | Se verifica contra el endpoint de resumen, sin gráfica. |
| CA-10 | CFP-9 | Sí | Se conserva como prueba de privacidad entre usuarios. |
| CA-11 | CFP-13 | Sí | Se complementa con CA-22. |
| CA-14 | CFP-20 | Sí | Se verifica con montos y porcentajes por categoría. |
| CA-15 | CFP-21 | Sí | Se verifica con rango inclusivo en la API. |
| CA-16 | CFP-22 | No | Gastos fijos quedaron fuera del Sprint 3 y pasan al backlog. |

## Matriz de trazabilidad

| Historia | Requisito | Criterio principal | Responsable |
|---|---|---|---|
| CFP-9 | RF-01 | CA-21 | Yahir |
| CFP-13 | RF-02 | CA-22 / CA-11 | Martín |
| CFP-14 | RF-11 | CA-23 / CA-07 | Luis Fernando |
| CFP-39 | RF-07/RF-08 | CA-25 | Martín |
| CFP-18 | RF-10 | CA-25 / CA-05 | Yahir |
| CFP-19 | RF-12 | CA-24 / CA-08 | Luis Fernando |
| CFP-20 | RF-13 | CA-24 / CA-14 | Luis Fernando |
| CFP-21 | RF-14 | CA-24 / CA-15 | Martín |
