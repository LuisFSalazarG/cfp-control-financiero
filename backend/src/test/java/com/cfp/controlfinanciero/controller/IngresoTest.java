package com.cfp.controlfinanciero.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.time.LocalDate;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ingresos;MODE=MySQL")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(statements = """
        CREATE TABLE IF NOT EXISTS ingreso (id BIGINT AUTO_INCREMENT PRIMARY KEY, usuario_id BIGINT NOT NULL,
          monto BIGINT NOT NULL, fecha DATE NOT NULL, nota VARCHAR(200), fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
        """)
class IngresoTest {
    @Autowired MockMvc mvc;

    private ResultActions alta(String json) throws Exception {
        return mvc.perform(post("/api/ingresos").with(httpBasic("a@ejemplo.invalid", "password"))
                .contentType("application/json").content(json));
    }

    @Test
    void registraYListaSoloIngresosPropiosEnElIntervalo() throws Exception {
        var hoy = LocalDate.now();
        alta("""
                {"monto":1250,"fecha":"%s"}
                """.formatted(hoy)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber()).andExpect(jsonPath("$.tipo").value("INGRESO"))
                .andExpect(jsonPath("$.fechaRegistro").isNotEmpty());
        for (String rango : new String[]{"", "?desde=" + hoy + "&hasta=" + hoy}) {
            mvc.perform(get("/api/ingresos" + rango).with(httpBasic("a@ejemplo.invalid", "password")))
                    .andExpect(status().isOk()).andExpect(jsonPath("$[0].monto").value(1250));
        }
        mvc.perform(get("/api/ingresos").with(httpBasic("b@ejemplo.invalid", "password")))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rechazaDatosInvalidosYExigeSesion() throws Exception {
        for (String monto : new String[]{"0", "-1", "0.95", "\"100\"", "9223372036854775808", "null"}) {
            alta("{\"fecha\":\"2026-12-04\",\"monto\":" + monto + "}").andExpect(status().isBadRequest());
        }
        alta("{\"monto\":1}").andExpect(status().isBadRequest());
        alta("{\"monto\":1,\"fecha\":\"2026-02-31\"}").andExpect(status().isBadRequest());
        alta("{\"monto\":1,\"fecha\":\"2026-12-04\",\"nota\":\"" + "x".repeat(201) + "\"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/ingresos?desde=2026-12-01").with(httpBasic("a@ejemplo.invalid", "password")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/ingresos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ingresos")).andExpect(status().isUnauthorized());
    }
}
