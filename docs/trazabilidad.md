# Trazabilidad: requisito → regla → criterio → código → prueba

| RF | Regla de negocio | CA | Código (backend) | Restricción en la base | Prueba automatizada | Caso manual |
|---|---|---|---|---|---|---|
| RF-01 Registrar usuario | Correo y cédula únicos; contraseña cifrada | CA-21 | `UsuarioController.registrar` | `uq_usuario_correo`, `uq_usuario_cedula` | `RegistroUsuarioTest` | CP-25 a CP-28 |
| RF-02 Registrar ingreso | RN-01 monto > 0; fecha obligatoria | CA-22, CA-11 | `IngresoController.registrar`, `IngresoRepository` | `ck_ingreso_monto_positivo`, `fk_ingreso_usuario` | `IngresoTest` | CP-29, CP-30 |
| RF-03 Registrar gasto | RN-01 monto > 0; RN-08 nota ≤ 200 | CA-01, CA-02, CA-03 | `GastoController`, `GastoService` | `ck_gasto_monto_positivo` | `GastoIntegrationTest` | CP-01 a CP-09 |
| RF-04 Categorías fijas | RN-02, RN-03 cinco categorías, no editables | CA-09 | `CategoriaController` (405 al modificar) | `ck_categoria_codigo` + triggers | `GastoIntegrationTest` | CP-07, CP-11 |
| RF-07 Presupuesto mensual | RN-01 monto > 0; uno por mes | CA-12 | `PresupuestoController`, `PresupuestoService` | `ck_presupuesto_monto`, `uq_presupuesto_usuario_mes` | `PresupuestoControllerTest` | CP-13, CP-14 |
| RF-07/08 Límite por categoría | Límite > 0; uno por usuario, categoría y mes | CA-25 | `LimiteCategoriaController`, `LimiteCategoriaRepository` | `ck_prescat_monto`, `uq_prescat_usuario_cat_mes` | `LimiteCategoriaTest` | CP-35, CP-36 |
| RF-08 Porcentaje gastado | gastado / límite × 100 | CA-13, CA-25 | `PresupuestoService`, vista `v_presupuesto_categoria_estado` | — | `PresupuestoControllerTest`, `LimiteCategoriaTest` | CP-15 |
| RF-09 Alertas 70/80/90 | RN-04 sin repetir en el mes; RN-06 con sugerencia | CA-04, CA-06, CA-17 a CA-20 | `PresupuestoService.evaluarYCrearAlerta` | `ck_alerta_nivel`, `uq_alerta_usuario_mes_nivel` | `PresupuestoControllerTest` | CP-16 a CP-21 |
| RF-10 Alerta por categoría | Al 70 %, con sugerencia, una vez por mes | CA-05, CA-25 | `PresupuestoCategoria.marcarAlertaSiCorresponde` (umbral 0.70), llamado desde `GastoService` | `alerta_70_emitida` (V2_1) | `AlertaCategoriaTest` | CP-37 |
| RF-11 Movimientos | Rango inclusivo; solo del usuario | CA-23, CA-07 | `ConsultaFinancieraController`, `ConsultaFinancieraRepository`, `RangoFechas` | vista `v_movimiento` | `ConsultaFinancieraTest` | CP-31, CP-32 |
| RF-12 Resumen Dashboard | RN-07 totales = suma de lo registrado | CA-24, CA-08 | `ConsultaFinancieraController` | vista `v_movimiento` | `ConsultaFinancieraTest` | CP-33 |
| RF-13 Por categoría | Porcentaje = monto / total; 0.0 sin egresos | CA-24, CA-14 | `ConsultaFinancieraController` | vista `v_gasto_por_categoria` | `ConsultaFinancieraTest` | CP-34 |
| RF-14 Filtro de fechas | `desde` y `hasta` juntos; 400 si falta uno o están invertidos | CA-24, CA-15 | `RangoFechas` | — | `ConsultaFinancieraTest` | CP-32 |
| RNF-03 Privacidad | Cada usuario solo ve lo suyo; 401 sin sesión | CA-10 | `SecurityConfig` y filtros por usuario | `fk_*_usuario` | Todas las clases de prueba | CP-10, CP-12, CP-22, CP-23, CP-38, CP-39 |

Ejemplo completo para la sustentación (RF-10):
RF-10 → RN-04/RN-06 → CA-25 → `PresupuestoCategoria.marcarAlertaSiCorresponde` → columna `alerta_70_emitida` → `AlertaCategoriaTest.alertaUnaVezPorUsuarioCategoriaYMes` → CP-37.
