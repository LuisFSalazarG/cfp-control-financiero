package com.cfp.controlfinanciero.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql(statements = {
    "CREATE TABLE IF NOT EXISTS ingreso (id BIGINT PRIMARY KEY, usuario_id BIGINT, monto BIGINT, fecha DATE, nota VARCHAR(200))",
    """
    CREATE VIEW IF NOT EXISTS v_movimiento AS
      SELECT 'INGRESO' tipo, id, usuario_id, fecha, monto, NULL categoria, nota FROM ingreso
      UNION ALL SELECT 'GASTO', g.id, g.usuario_id, g.fecha, g.monto, c.codigo, g.nota
      FROM gasto g JOIN categoria c ON c.id=g.categoria_id;
    """
})
class ConsultaFinancieraTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    private ResultActions consultar(String ruta, String rango) throws Exception {
        return mvc.perform(get("/api/" + ruta + rango).with(httpBasic("a@ejemplo.invalid", "password")));
    }

    @Test
    void totalesConcuerdanConAmbosExtremosYExcluyenOtraCuenta() throws Exception {
        db.update("""
                INSERT INTO ingreso SELECT id, id, 300, DATE '2036-04-01', NULL FROM usuario
                WHERE correo IN ('a@ejemplo.invalid','b@ejemplo.invalid')
                """);
        db.update("""
                INSERT INTO gasto (usuario_id,categoria_id,fecha,monto,fecha_registro)
                SELECT u.id,c.id,DATE '2036-04-02',100,CURRENT_TIMESTAMP
                FROM usuario u CROSS JOIN categoria c WHERE c.codigo='HOGAR' AND u.correo='a@ejemplo.invalid'
                """);
        String rango = "?desde=2036-04-01&hasta=2036-04-02";
        consultar("movimientos", rango).andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientos.length()").value(2))
                .andExpect(jsonPath("$.totalIngresos").value(300)).andExpect(jsonPath("$.totalEgresos").value(100))
                .andExpect(jsonPath("$.diferencia").value(200));
        consultar("dashboard/resumen", rango).andExpect(jsonPath("$.diferencia").value(200));
        consultar("dashboard/categorias", rango).andExpect(jsonPath("$.totalEgresos").value(100))
                .andExpect(jsonPath("$.categorias[?(@.categoria == 'HOGAR')].porcentaje").value(100.0));
        consultar("dashboard/categorias", "?desde=2036-04-01&hasta=2036-04-01")
                .andExpect(jsonPath("$.totalEgresos").value(0))
                .andExpect(jsonPath("$.categorias[0].porcentaje").value(0));
    }

    @Test
    void rechazaRangosInvalidosYExigeSesion() throws Exception {
        for (String ruta : List.of("movimientos", "dashboard/resumen", "dashboard/categorias")) {
            mvc.perform(get("/api/" + ruta)).andExpect(status().isUnauthorized());
            consultar(ruta, "?desde=2036-04-01").andExpect(status().isBadRequest());
            consultar(ruta, "?desde=2036-04-02&hasta=2036-04-01").andExpect(status().isBadRequest());
            consultar(ruta, "").andExpect(status().isOk());
        }
    }
}
