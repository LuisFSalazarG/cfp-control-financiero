-- CFP-35 | Control Financiero Personal | Sprint 3
-- Motor: MySQL 8.0.19 o posterior. Ejecutar UNA SOLA VEZ, despues de V2
-- (y de V2_1 y V2_2 de CFP-18; esta V3 no depende de esas columnas).
-- Agrega:
--   * ingreso                        -> registrar ingresos (RF-02, CFP-13)
--   * v_movimiento                   -> ingresos y gastos en una sola lista (RF-11, CFP-14; RF-14, CFP-21)
--   * v_resumen_mensual              -> ingresos vs. egresos por mes (RF-12, CFP-19)
--   * v_gasto_por_categoria          -> peso de cada categoria en los gastos del mes (RF-13, CFP-20)
--   * v_presupuesto_categoria_estado -> limite, gastado y porcentaje por categoria (RF-07/RF-08, CFP-39)
-- Los nombres coinciden con el contrato del Sprint 3 (docs/contrato-sprint3.md).

USE cfp_dev;

-- RF-02: ingreso del usuario. Igual que gasto, pero sin categoria
-- (las cinco categorias son solo para gastos).
CREATE TABLE ingreso (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT UNSIGNED NOT NULL,
    monto BIGINT NOT NULL,
    fecha DATE NOT NULL,
    nota VARCHAR(200) NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT ck_ingreso_monto_positivo CHECK (monto > 0),
    CONSTRAINT fk_ingreso_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_ingreso_usuario_fecha (usuario_id, fecha)
) ENGINE=InnoDB;

-- RF-11 y RF-14: todos los movimientos (ingresos y gastos) en una sola lista.
-- Se filtra por usuario_id y por rango de fechas (inclusivo).
CREATE VIEW v_movimiento AS
    SELECT 'INGRESO' AS tipo, i.id, i.usuario_id, i.fecha, i.monto,
           NULL AS categoria, i.nota
    FROM ingreso i
    UNION ALL
    SELECT 'GASTO' AS tipo, g.id, g.usuario_id, g.fecha, g.monto,
           c.codigo AS categoria, g.nota
    FROM gasto g
    JOIN categoria c ON c.id = g.categoria_id;

-- RF-12: ingresos vs. egresos por usuario y mes.
CREATE VIEW v_resumen_mensual AS
    SELECT usuario_id,
           YEAR(fecha) AS anio,
           MONTH(fecha) AS mes,
           SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE 0 END) AS total_ingresos,
           SUM(CASE WHEN tipo = 'GASTO' THEN monto ELSE 0 END) AS total_gastos,
           SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE -monto END) AS balance
    FROM v_movimiento
    GROUP BY usuario_id, YEAR(fecha), MONTH(fecha);

-- RF-13: peso de cada categoria en los gastos del mes (total y porcentaje).
CREATE VIEW v_gasto_por_categoria AS
    SELECT g.usuario_id,
           YEAR(g.fecha) AS anio,
           MONTH(g.fecha) AS mes,
           c.codigo AS categoria,
           SUM(g.monto) AS total,
           ROUND(100 * SUM(g.monto)
                 / SUM(SUM(g.monto)) OVER (PARTITION BY g.usuario_id, YEAR(g.fecha), MONTH(g.fecha)), 2)
               AS porcentaje
    FROM gasto g
    JOIN categoria c ON c.id = g.categoria_id
    GROUP BY g.usuario_id, YEAR(g.fecha), MONTH(g.fecha), c.codigo;

-- RF-07/RF-08 (CFP-39): limite de cada categoria, cuanto lleva gastado y porcentaje.
-- Usa presupuesto_categoria (V2): un limite positivo por usuario, categoria, mes y anio.
CREATE VIEW v_presupuesto_categoria_estado AS
    SELECT pc.id,
           pc.usuario_id,
           pc.anio,
           pc.mes,
           c.codigo AS categoria,
           pc.monto_limite,
           COALESCE(SUM(g.monto), 0) AS gastado,
           ROUND(100 * COALESCE(SUM(g.monto), 0) / pc.monto_limite, 2) AS porcentaje_gastado
    FROM presupuesto_categoria pc
    JOIN categoria c ON c.id = pc.categoria_id
    LEFT JOIN gasto g
           ON g.usuario_id = pc.usuario_id
          AND g.categoria_id = pc.categoria_id
          AND YEAR(g.fecha) = pc.anio
          AND MONTH(g.fecha) = pc.mes
    GROUP BY pc.id, pc.usuario_id, pc.anio, pc.mes, c.codigo, pc.monto_limite;

-- Verificacion: deben aparecer 7 tablas (BASE TABLE) y 4 vistas (VIEW).
SHOW FULL TABLES;
