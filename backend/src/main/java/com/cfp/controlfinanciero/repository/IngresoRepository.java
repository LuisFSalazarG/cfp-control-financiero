package com.cfp.controlfinanciero.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class IngresoRepository {
    public record Ingreso(long id, String tipo, long monto, LocalDate fecha, String nota, LocalDateTime fechaRegistro) {}

    private final JdbcClient db;

    public IngresoRepository(JdbcClient db) {
        this.db = db;
    }

    private static final String SELECT = """
            SELECT i.id, 'INGRESO' AS tipo, i.monto, i.fecha, i.nota, i.fecha_registro AS fechaRegistro
            FROM ingreso i JOIN usuario u ON u.id = i.usuario_id
            WHERE u.correo = :correo
            """;

    @Transactional
    public Ingreso registrar(String correo, long monto, LocalDate fecha, String nota) {
        var clave = new GeneratedKeyHolder();
        db.sql("""
                INSERT INTO ingreso (usuario_id, monto, fecha, nota)
                VALUES ((SELECT id FROM usuario WHERE correo = :correo), :monto, :fecha, :nota)
                """).param("correo", correo).param("monto", monto).param("fecha", fecha)
                .param("nota", nota, java.sql.Types.VARCHAR).update(clave, "id");
        return db.sql(SELECT + " AND i.id = :id").param("correo", correo)
                .param("id", clave.getKey().longValue()).query(Ingreso.class).single();
    }

    public List<Ingreso> listar(String correo, LocalDate desde, LocalDate hasta) {
        return db.sql(SELECT + " AND i.fecha BETWEEN :desde AND :hasta ORDER BY i.fecha, i.id")
                .param("correo", correo).param("desde", desde).param("hasta", hasta).query(Ingreso.class).list();
    }
}
