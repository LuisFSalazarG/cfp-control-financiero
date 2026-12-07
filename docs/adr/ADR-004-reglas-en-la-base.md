# ADR-004 — Reglas de negocio críticas también como restricciones de la base

- **Estado:** Aceptada · Sprints 1 a 3
- **Contexto:** una regla validada solo en el código se puede saltar con un error de programación o un script.
- **Decisión:** las reglas críticas se repiten en MySQL:
  - Montos mayores que cero: `ck_gasto_monto_positivo`, `ck_ingreso_monto_positivo`, `ck_presupuesto_monto`, `ck_prescat_monto` (RN-01).
  - Cinco categorías fijas: `ck_categoria_codigo` y triggers que bloquean insertar, cambiar o borrar categorías (RN-02, RN-03).
  - Un presupuesto por usuario y mes: `uq_presupuesto_usuario_mes`; un límite por usuario, categoría y mes: `uq_prescat_usuario_cat_mes`.
  - Alertas sin repetirse: `uq_alerta_usuario_mes_nivel` y niveles solo 70, 80 o 90 (`ck_alerta_nivel`) (RN-04).
  - Correo y cédula únicos: `uq_usuario_correo`, `uq_usuario_cedula`.
- **Criterio (interesados):** el usuario necesita que nunca entre un dato inválido (montos en cero, categorías inventadas, alertas repetidas); la stakeholder pidió categorías fijas; la base es la última línea de defensa si el código falla.
- **Consecuencias:** aunque falle el código, la base rechaza el dato. La API traduce esos rechazos a 400, 409 o 422.
