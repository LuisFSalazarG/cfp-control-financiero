-- CFP-35 | Datos semilla para la demo del Dashboard (solo DESARROLLO)
-- Ejecutar despues de la V3 y despues de arrancar el backend una vez con MySQL
-- (el backend crea los usuarios a@ejemplo.invalid y b@ejemplo.invalid).
-- Carga 3 meses (los dos anteriores y el actual) con las 5 categorias, ingresos y gastos,
-- y el gasto mensual y los limites por categoria del mes actual.

USE cfp_dev;

SET @u := COALESCE(
    (SELECT id FROM usuario WHERE correo = 'a@ejemplo.invalid'),
    (SELECT id FROM usuario WHERE correo = 'pruebas@ejemplo.invalid'));
SET @alim := (SELECT id FROM categoria WHERE codigo = 'ALIMENTACION');
SET @trans := (SELECT id FROM categoria WHERE codigo = 'TRANSPORTE');
SET @entre := (SELECT id FROM categoria WHERE codigo = 'ENTRETENIMIENTO');
SET @hogar := (SELECT id FROM categoria WHERE codigo = 'HOGAR');
SET @otros := (SELECT id FROM categoria WHERE codigo = 'OTROS');
SET @m0 := DATE_FORMAT(CURDATE(), '%Y-%m-01');
SET @m1 := DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH, '%Y-%m-01');
SET @m2 := DATE_FORMAT(CURDATE() - INTERVAL 2 MONTH, '%Y-%m-01');

-- Ingresos de los 3 meses
INSERT INTO ingreso (usuario_id, monto, fecha, nota) VALUES
    (@u, 2500000, @m2, 'Salario'),
    (@u, 200000, @m2 + INTERVAL 17 DAY, 'Trabajo independiente'),
    (@u, 2500000, @m1, 'Salario'),
    (@u, 300000, @m1 + INTERVAL 14 DAY, 'Trabajo independiente'),
    (@u, 2500000, @m0, 'Salario'),
    (@u, 150000, @m0 + INTERVAL 9 DAY, 'Venta de articulo');

-- Gastos de hace dos meses (5 categorias)
INSERT INTO gasto (usuario_id, categoria_id, monto, fecha, nota) VALUES
    (@u, @hogar, 800000, @m2 + INTERVAL 4 DAY, 'Arriendo'),
    (@u, @alim, 420000, @m2 + INTERVAL 6 DAY, 'Mercado'),
    (@u, @trans, 160000, @m2 + INTERVAL 9 DAY, 'Transporte'),
    (@u, @entre, 180000, @m2 + INTERVAL 13 DAY, 'Salidas'),
    (@u, @otros, 70000, @m2 + INTERVAL 21 DAY, 'Varios');

-- Gastos del mes anterior (5 categorias)
INSERT INTO gasto (usuario_id, categoria_id, monto, fecha, nota) VALUES
    (@u, @hogar, 800000, @m1 + INTERVAL 4 DAY, 'Arriendo'),
    (@u, @alim, 450000, @m1 + INTERVAL 7 DAY, 'Mercado'),
    (@u, @trans, 180000, @m1 + INTERVAL 10 DAY, 'Transporte'),
    (@u, @entre, 220000, @m1 + INTERVAL 15 DAY, 'Cine y salidas'),
    (@u, @otros, 90000, @m1 + INTERVAL 20 DAY, 'Varios');

-- Gastos del mes actual (5 categorias)
INSERT INTO gasto (usuario_id, categoria_id, monto, fecha, nota) VALUES
    (@u, @hogar, 800000, @m0 + INTERVAL 4 DAY, 'Arriendo'),
    (@u, @alim, 380000, @m0 + INTERVAL 6 DAY, 'Mercado'),
    (@u, @trans, 120000, @m0 + INTERVAL 8 DAY, 'Transporte'),
    (@u, @entre, 150000, @m0 + INTERVAL 11 DAY, 'Concierto'),
    (@u, @otros, 40000, @m0 + INTERVAL 12 DAY, 'Varios');

-- Gasto mensual del mes actual (RF-07). Si ya existe, se actualiza.
INSERT INTO presupuesto (usuario_id, mes, anio, monto_limite)
VALUES (@u, MONTH(@m0), YEAR(@m0), 2000000) AS nuevo
ON DUPLICATE KEY UPDATE monto_limite = nuevo.monto_limite;

-- Limites por categoria del mes actual (CFP-39). Entretenimiento queda en 75 % para la demo de alertas.
INSERT INTO presupuesto_categoria (usuario_id, categoria_id, mes, anio, monto_limite) VALUES
    (@u, @hogar, MONTH(@m0), YEAR(@m0), 900000),
    (@u, @alim, MONTH(@m0), YEAR(@m0), 600000),
    (@u, @trans, MONTH(@m0), YEAR(@m0), 250000),
    (@u, @entre, MONTH(@m0), YEAR(@m0), 200000),
    (@u, @otros, MONTH(@m0), YEAR(@m0), 150000) AS nuevo
ON DUPLICATE KEY UPDATE monto_limite = nuevo.monto_limite;

-- Verificacion
SELECT * FROM v_resumen_mensual WHERE usuario_id = @u ORDER BY anio, mes;
SELECT * FROM v_gasto_por_categoria WHERE usuario_id = @u ORDER BY anio, mes, total DESC;
SELECT categoria, monto_limite, gastado, porcentaje_gastado
FROM v_presupuesto_categoria_estado WHERE usuario_id = @u ORDER BY porcentaje_gastado DESC;
