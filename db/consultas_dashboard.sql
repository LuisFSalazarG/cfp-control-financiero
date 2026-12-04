-- CFP-35 | Consultas de referencia para Backend (CFP-36/CFP-39) y Calidad (CFP-37)
-- Siguen el contrato del Sprint 3 (docs/contrato-sprint3.md). Cambiar @u, @desde y @hasta.
-- El rango de fechas es inclusivo.

USE cfp_dev;

SET @u := (SELECT id FROM usuario WHERE correo = 'a@ejemplo.invalid');
SET @desde := DATE_FORMAT(CURDATE(), '%Y-%m-01');
SET @hasta := LAST_DAY(CURDATE());

-- GET /api/movimientos (RF-11, CFP-14): movimientos del rango, mas recientes primero.
SELECT tipo, id, fecha, monto, categoria, nota
FROM v_movimiento
WHERE usuario_id = @u AND fecha BETWEEN @desde AND @hasta
ORDER BY fecha DESC, tipo;

-- GET /api/movimientos y GET /api/dashboard/resumen (RF-12 y RF-14, CFP-19 y CFP-21):
-- total de ingresos, egresos y diferencia en el rango.
SELECT COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN monto END), 0) AS ingresos,
       COALESCE(SUM(CASE WHEN tipo = 'GASTO' THEN monto END), 0) AS egresos,
       COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE -monto END), 0) AS diferencia
FROM v_movimiento
WHERE usuario_id = @u AND fecha BETWEEN @desde AND @hasta;

-- GET /api/dashboard/categorias (RF-13, CFP-20): peso de cada categoria en el rango.
-- Si no hay egresos no devuelve filas (el backend responde porcentajes en 0.0).
SELECT categoria,
       SUM(monto) AS monto,
       ROUND(100 * SUM(monto) / SUM(SUM(monto)) OVER (), 2) AS porcentaje
FROM v_movimiento
WHERE usuario_id = @u AND tipo = 'GASTO' AND fecha BETWEEN @desde AND @hasta
GROUP BY categoria
ORDER BY monto DESC;

-- GET /api/presupuestos/categorias (RF-07/RF-08, CFP-39): limite, gastado y porcentaje por categoria del mes.
SELECT categoria, monto_limite, gastado, porcentaje_gastado
FROM v_presupuesto_categoria_estado
WHERE usuario_id = @u AND anio = YEAR(CURDATE()) AND mes = MONTH(CURDATE())
ORDER BY porcentaje_gastado DESC;

-- Gasto acumulado del mes actual (RF-08): base del porcentaje del gasto mensual.
SELECT total_gastos AS gasto_acumulado_mes
FROM v_resumen_mensual
WHERE usuario_id = @u AND anio = YEAR(CURDATE()) AND mes = MONTH(CURDATE());

-- Ingresos vs. egresos por mes (RF-12): historico para la grafica.
SELECT anio, mes, total_ingresos, total_gastos, balance
FROM v_resumen_mensual
WHERE usuario_id = @u
ORDER BY anio, mes;
