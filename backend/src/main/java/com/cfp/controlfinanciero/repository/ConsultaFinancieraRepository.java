package com.cfp.controlfinanciero.repository;

import com.cfp.controlfinanciero.dto.RangoFechas;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ConsultaFinancieraRepository {
    public record Movimiento(long id, String tipo, BigDecimal monto, LocalDate fecha, String categoria, String nota) {}
    public record Totales(BigDecimal ingresos, BigDecimal egresos) {}
    public record GastoCategoria(String categoria, BigDecimal monto) {}

    private final JdbcTemplate db;

    public ConsultaFinancieraRepository(JdbcTemplate db) {
        this.db = db;
    }

    public List<Movimiento> movimientos(String correo, RangoFechas rango) {
        return db.query("""
                SELECT m.id, m.tipo, m.monto, m.fecha, m.categoria, m.nota
                FROM v_movimiento m JOIN usuario u ON u.id = m.usuario_id
                WHERE u.correo = ? AND m.fecha BETWEEN ? AND ?
                ORDER BY m.fecha, m.tipo, m.id
                """, (rs, fila) -> new Movimiento(rs.getLong("id"), rs.getString("tipo"),
                rs.getBigDecimal("monto"), rs.getDate("fecha").toLocalDate(),
                rs.getString("categoria"), rs.getString("nota")), correo, rango.desde(), rango.hasta());
    }

    public Totales resumen(String correo, RangoFechas rango) {
        return db.queryForObject("""
                SELECT COALESCE(SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto ELSE 0 END), 0) ingresos,
                       COALESCE(SUM(CASE WHEN m.tipo = 'GASTO' THEN m.monto ELSE 0 END), 0) egresos
                FROM v_movimiento m JOIN usuario u ON u.id = m.usuario_id
                WHERE u.correo = ? AND m.fecha BETWEEN ? AND ?
                """, (rs, fila) -> new Totales(rs.getBigDecimal("ingresos"), rs.getBigDecimal("egresos")),
                correo, rango.desde(), rango.hasta());
    }

    public List<GastoCategoria> gastosPorCategoria(String correo, RangoFechas rango) {
        return db.query("""
                SELECT c.codigo, COALESCE(SUM(g.monto), 0) monto
                FROM categoria c JOIN usuario u ON u.correo = ?
                LEFT JOIN gasto g ON g.categoria_id = c.id AND g.usuario_id = u.id AND g.fecha BETWEEN ? AND ?
                GROUP BY c.codigo ORDER BY c.codigo
                """, (rs, fila) -> new GastoCategoria(rs.getString("codigo"), rs.getBigDecimal("monto")),
                correo, rango.desde(), rango.hasta());
    }
}
