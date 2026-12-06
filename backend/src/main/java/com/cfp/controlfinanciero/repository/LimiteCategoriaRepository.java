package com.cfp.controlfinanciero.repository;

import com.cfp.controlfinanciero.exception.UnprocessableException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Repository
public class LimiteCategoriaRepository {
    public record Limite(String categoria, int mes, int anio, BigDecimal montoLimite,
                         BigDecimal gastado, BigDecimal porcentajeGastado) {}

    private final JdbcClient db;

    public LimiteCategoriaRepository(JdbcClient db) {
        this.db = db;
    }

    private static final String ESTADOS = """
            SELECT c.codigo AS categoria, p.mes, p.anio, p.monto_limite AS montoLimite,
                   COALESCE(SUM(g.monto), 0) AS gastado,
                   ROUND(COALESCE(SUM(g.monto), 0) * 100.0 / p.monto_limite, 2) AS porcentajeGastado
            FROM presupuesto_categoria p JOIN usuario u ON u.id = p.usuario_id
            JOIN categoria c ON c.id = p.categoria_id
            LEFT JOIN gasto g ON g.usuario_id = u.id AND g.categoria_id = c.id
                AND g.fecha BETWEEN :inicio AND :fin
            WHERE u.correo = :correo AND p.mes = :mes AND p.anio = :anio
            """;

    private JdbcClient.StatementSpec consulta(String correo, YearMonth periodo, String filtro) {
        return db.sql(ESTADOS + filtro + " GROUP BY c.codigo, p.mes, p.anio, p.monto_limite ORDER BY c.codigo")
                .param("correo", correo).param("mes", periodo.getMonthValue()).param("anio", periodo.getYear())
                .param("inicio", periodo.atDay(1)).param("fin", periodo.atEndOfMonth());
    }

    public List<Limite> listar(String correo, YearMonth periodo) {
        return consulta(correo, periodo, "").query(Limite.class).list();
    }

    @Transactional
    public Limite guardar(String correo, String categoria, long monto, YearMonth periodo) {
        long categoriaId = db.sql("SELECT id FROM categoria WHERE codigo = :codigo")
                .param("codigo", categoria).query(Long.class).optional()
                .orElseThrow(() -> new UnprocessableException("La categoría no existe"));
        db.sql("""
                INSERT INTO presupuesto_categoria (usuario_id, categoria_id, mes, anio, monto_limite, alerta_70_emitida)
                VALUES ((SELECT id FROM usuario WHERE correo = :correo), :categoriaId, :mes, :anio, :monto, FALSE)
                ON DUPLICATE KEY UPDATE monto_limite = :monto
                """).param("correo", correo).param("categoriaId", categoriaId).param("mes", periodo.getMonthValue())
                .param("anio", periodo.getYear()).param("monto", monto).update();
        return consulta(correo, periodo, " AND c.id = :categoriaId")
                .param("categoriaId", categoriaId).query(Limite.class).single();
    }
}
