# Backlog pendiente (priorizado) — después de v1.0.0

Lo que queda para que otro equipo continúe el producto, en orden de prioridad.

| Prioridad | Ítem | Requisito | Por qué sigue | Notas para quien continúe |
|---|---|---|---|---|
| P1 | CFP-22 · Gastos fijos mensuales | RF-06 · CA-16 | Lo pidió la stakeholder; salió del Sprint 3 por tiempo | Tabla `gasto_fijo` (usuario, categoría, monto, día del mes) y un proceso mensual que genere los gastos. El diseño quedó en el historial del PR #18 |
| P1 | CFP-28 · Corregir o eliminar un gasto | RF-15 | Hoy un gasto mal registrado no se puede arreglar | `PUT` y `DELETE /api/gastos/{id}`; recalcular alertas después del cambio |
| P1 | Frontend web y gráficas del Dashboard | RF-12, RF-13 | El MVP se entregó solo como API | Los endpoints `/api/dashboard/*` ya devuelven los datos listos para graficar |
| P2 | Formato entero de `montoLimite` | Contrato Sprint 3 | Problema conocido #1 de la release | Convertir el DECIMAL a `long` en `LimiteCategoriaRepository` |
| P2 | Alertas por categoría al 80 % y 90 % | RF-10 | Hoy la alerta por categoría es solo al 70 % | Reutilizar la lógica de niveles del presupuesto mensual |
| P2 | Migraciones automáticas con Flyway y CI con MySQL | ADR-003 | Las migraciones se corren a mano y el CI usa H2 | Renombrar los scripts al formato de Flyway; usar Testcontainers en el CI |
| P2 | Prueba automatizada del reinicio mensual (CA-20) | RF-09 · CA-20 | No se puede probar por API sin cambiar la fecha | Inyectar un `Clock` en los servicios |
| P3 | Autenticación con tokens (JWT) y recuperación de contraseña | RNF-03 | HTTP Basic es suficiente para el MVP, no para producción | Mantener BCrypt |
| P3 | Documentación OpenAPI generada desde el código | — | Hoy `openapi.yaml` se mantiene a mano | Agregar springdoc-openapi |
