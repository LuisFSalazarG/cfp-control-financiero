-- CFP-35 | Pruebas de la tabla ingreso y de las vistas del Sprint 3 (MySQL Workbench)
-- Ejecutar DESPUES de V3, sobre una base limpia (sin datos semilla).
-- Ejecutar cada instruccion por separado (Ctrl + Enter): las que deben fallar detienen el rayo.

USE cfp_dev;

-- 1. Valido: ingreso de $2.500.000. ESPERADO: se guarda.
INSERT INTO ingreso (usuario_id, monto, fecha, nota) VALUES (1, 2500000, '2026-11-01', 'Prueba V3');
-- 2. Ingreso en 0. ESPERADO: Error 3819 ck_ingreso_monto_positivo (RN-01).
INSERT INTO ingreso (usuario_id, monto, fecha, nota) VALUES (1, 0, '2026-11-01', 'Prueba V3');
-- 3. Ingreso sin fecha. ESPERADO: Error 1048 Column 'fecha' cannot be null (RN-01).
INSERT INTO ingreso (usuario_id, monto, fecha, nota) VALUES (1, 100000, NULL, 'Prueba V3');
-- 4. Ingreso de un usuario que no existe. ESPERADO: Error 1452 foreign key.
INSERT INTO ingreso (usuario_id, monto, fecha, nota) VALUES (999, 100000, '2026-11-01', 'Prueba V3');
-- 5. Valido: limite de $200.000 para ENTRETENIMIENTO en noviembre (CFP-39). ESPERADO: se guarda.
INSERT INTO presupuesto_categoria (usuario_id, categoria_id, mes, anio, monto_limite)
VALUES (1, (SELECT id FROM categoria WHERE codigo = 'ENTRETENIMIENTO'), 11, 2026, 200000);
-- 6. Valido: gasto de $150.000 en ENTRETENIMIENTO en noviembre. ESPERADO: se guarda.
INSERT INTO gasto (usuario_id, categoria_id, monto, fecha, nota)
VALUES (1, (SELECT id FROM categoria WHERE codigo = 'ENTRETENIMIENTO'), 150000, '2026-11-10', 'Prueba V3');
-- 7. Estado por categoria. ESPERADO: 1 fila, ENTRETENIMIENTO, limite 200000, gastado 150000, 75.00 %.
SELECT categoria, monto_limite, gastado, porcentaje_gastado
FROM v_presupuesto_categoria_estado WHERE usuario_id = 1 AND anio = 2026 AND mes = 11;
-- 8. Movimientos de noviembre. ESPERADO: 2 filas, un INGRESO (2500000) y un GASTO (150000, ENTRETENIMIENTO).
SELECT tipo, fecha, monto, categoria, nota
FROM v_movimiento WHERE usuario_id = 1 AND fecha BETWEEN '2026-11-01' AND '2026-11-30';

-- Limpieza: borra solo los datos de esta prueba.
DELETE FROM gasto WHERE id > 0 AND nota = 'Prueba V3';
DELETE FROM ingreso WHERE id > 0 AND nota = 'Prueba V3';
DELETE FROM presupuesto_categoria WHERE id > 0 AND usuario_id = 1 AND anio = 2026 AND mes = 11;
