-- Aplicar una vez después de V2_1. Las emisiones históricas conservan datos desconocidos como NULL.
USE cfp_dev;

ALTER TABLE presupuesto_categoria
    ADD COLUMN alerta_70_fecha DATETIME(6) NULL,
    ADD COLUMN alerta_70_porcentaje DECIMAL(25,2) NULL;
