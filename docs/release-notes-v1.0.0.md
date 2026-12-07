# Release notes — Control Financiero Personal · v1.0.0

| Campo | Contenido |
|---|---|
| **Versión y fecha** | v1.0.0 · [fecha en que se une develop → main] |
| **Rama y etiqueta** | `main`, etiqueta `v1.0.0` (develop → main por PR) |
| **Responsable de la release** | Martín Pardo Aguilar (Integración) |
| **Equipo** | Equipo 3 · Proyecto de Desarrollo de Software 2026-3 · UAM |

## Qué es

API REST para que una persona registre sus ingresos y gastos en cinco categorías
fijas, defina un presupuesto mensual y por categoría, reciba alertas con sugerencia
y consulte un Dashboard. El MVP se entrega **solo como backend**; la interfaz
gráfica quedó fuera por acuerdo con la stakeholder.

## Incluye (ítems Hechos)

| Sprint | Historia | Requisito | Qué hace |
|---|---|---|---|
| 1 | CFP-10 / CFP-26 | RF-03, RF-04, RF-05 | Registrar gastos con monto, categoría fija, fecha y nota; listar gastos del mes |
| 2 | CFP-31 | RF-07, RF-08, RF-09 | Presupuesto mensual, porcentaje gastado y alertas al 70, 80 y 90 % con sugerencia |
| 3 | CFP-9 | RF-01 | Registro de usuario con contraseña cifrada (BCrypt) y consulta de datos propios |
| 3 | CFP-13 | RF-02 | Registro y consulta de ingresos |
| 3 | CFP-14 | RF-11 | Movimientos (ingresos + gastos) por rango de fechas con totales |
| 3 | CFP-39 | RF-07, RF-08 | Límite de presupuesto por categoría con gastado y porcentaje |
| 3 | CFP-18 | RF-10 | Alerta por categoría al llegar al 70 %, con sugerencia y sin duplicados |
| 3 | CFP-19 | RF-12 | Dashboard: ingresos, egresos y diferencia |
| 3 | CFP-20 | RF-13 | Dashboard: monto y porcentaje por categoría |
| 3 | CFP-21 | RF-14 | Filtro por rango de fechas en las consultas del Dashboard |

Endpoints: ver [openapi.yaml](openapi.yaml) y [contrato-sprint3.md](contrato-sprint3.md).

## Fuera de esta versión

- CFP-22 — Gastos fijos mensuales (RF-06).
- CFP-28 — Corregir o eliminar gastos (RF-15).
- Frontend y gráficas del Dashboard.
- Detalle en [backlog-pendiente.md](backlog-pendiente.md).

## Problemas conocidos

| # | Problema | Impacto | Acción |
|---|---|---|---|
| 1 | `montoLimite` en `/api/presupuestos/categorias` sale con decimales (`200000.00`); el contrato pide enteros en COP | Bajo: el valor es correcto, solo cambia el formato | Backlog |
| 2 | CA-20 (reinicio mensual de alertas) no se puede probar por API sin cambiar la fecha del sistema | Bajo: la regla se garantiza en la base con la restricción única por mes | Backlog: prueba automatizada con reloj simulado |
| 3 | El CI prueba con H2; las migraciones de MySQL se ejecutan a mano | Medio: un error de migración solo se ve al montar MySQL | Backlog: Flyway y CI con MySQL |
| [completar] | Defectos que reporte Calidad en CP-25 a CP-40 | | |

## Cómo ejecutar

Ver la sección **Cómo ejecutar** del [README](../README.md): montar la base con los
scripts de `db/` en orden, arrancar el backend con `mvn spring-boot:run` y probar con
la colección de Postman.
