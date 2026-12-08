package com.cfp.controlfinanciero.controller;

import java.time.LocalDate;
import com.cfp.controlfinanciero.domain.Gasto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:limites;MODE=MySQL")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(statements = """
        CREATE TABLE IF NOT EXISTS presupuesto_categoria (id BIGINT AUTO_INCREMENT PRIMARY KEY,
          usuario_id BIGINT NOT NULL, categoria_id BIGINT NOT NULL, mes INT NOT NULL, anio INT NOT NULL,
          monto_limite DECIMAL(15,2) NOT NULL, alerta_70_emitida BOOLEAN DEFAULT FALSE,
          UNIQUE(usuario_id,categoria_id,mes,anio));
        """)
class LimiteCategoriaTest {
    private static final String RUTA = "/api/presupuestos/categorias";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    private ResultActions definir(String categoria, String monto) throws Exception {
        return mvc.perform(post(RUTA).with(httpBasic("a@ejemplo.invalid", "password")).contentType("application/json")
                .content("{\"categoria\":\"" + categoria + "\",\"montoLimite\":" + monto + "}"));
    }

    @Test
    void actualizaLaMismaFilaYConservaLaAlerta() throws Exception {
        definir("HOGAR", "200000").andExpect(status().isCreated()).andExpect(jsonPath("$.montoLimite", org.hamcrest.Matchers.instanceOf(Integer.class)))
                .andExpect(jsonPath("$.gastado").value(0));
        db.update("UPDATE presupuesto_categoria SET alerta_70_emitida=true");
        db.update("""
                INSERT INTO gasto(usuario_id,categoria_id,fecha,monto,fecha_registro)
                SELECT u.id,c.id,?,140000,CURRENT_TIMESTAMP FROM usuario u JOIN categoria c ON c.codigo='HOGAR'
                WHERE u.correo='a@ejemplo.invalid'
                """, LocalDate.now(Gasto.ZONA_HORARIA));
        definir("HOGAR", "280000").andExpect(status().isCreated())
                .andExpect(jsonPath("$.gastado").value(140000)).andExpect(jsonPath("$.porcentajeGastado").value(50));
        mvc.perform(get(RUTA).with(httpBasic("a@ejemplo.invalid", "password"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].montoLimite").value(280000));
        org.junit.jupiter.api.Assertions.assertEquals(1, db.queryForObject(
                "SELECT COUNT(*) FROM presupuesto_categoria WHERE alerta_70_emitida=true", Integer.class));
        mvc.perform(get(RUTA).with(httpBasic("b@ejemplo.invalid", "password"))).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void validaLimiteCategoriaYSesion() throws Exception {
        for (String monto : new String[]{"0", "-3", "0.99", "10000000000000", "null"}) {
            definir("HOGAR", monto).andExpect(status().isBadRequest());
        }
        definir("INEXISTENTE", "1").andExpect(status().isUnprocessableEntity());
        mvc.perform(get(RUTA)).andExpect(status().isUnauthorized());
        mvc.perform(post(RUTA)).andExpect(status().isUnauthorized());
    }
}
