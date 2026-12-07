# ADR-005 — Vistas SQL para movimientos y Dashboard (calcular, no guardar)

- **Estado:** Aceptada · Sprint 3
- **Contexto:** los totales del Dashboard deben coincidir siempre con lo registrado (RN-07). Guardar totales en tablas obliga a mantenerlos sincronizados.
- **Decisión:** crear vistas que calculan al momento: `v_movimiento`, `v_resumen_mensual`, `v_gasto_por_categoria` y `v_presupuesto_categoria_estado`.
- **Criterio (interesados):** el usuario debe ver totales que coincidan siempre con lo que registró (RN-07); para el equipo, una vista evita mantener totales sincronizados a mano.
- **Consecuencias:** los totales nunca se desactualizan. Las consultas dependen de la V3, por eso esa migración debe ejecutarse antes de usar la API.
