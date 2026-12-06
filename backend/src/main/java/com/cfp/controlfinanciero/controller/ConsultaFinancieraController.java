package com.cfp.controlfinanciero.controller;

import com.cfp.controlfinanciero.dto.RangoFechas;
import com.cfp.controlfinanciero.repository.ConsultaFinancieraRepository;
import com.cfp.controlfinanciero.repository.ConsultaFinancieraRepository.GastoCategoria;
import com.cfp.controlfinanciero.repository.ConsultaFinancieraRepository.Movimiento;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ConsultaFinancieraController {
    public record Movimientos(LocalDate desde, LocalDate hasta, List<Movimiento> movimientos,
                              BigDecimal totalIngresos, BigDecimal totalEgresos, BigDecimal diferencia) {}
    public record Resumen(LocalDate desde, LocalDate hasta, BigDecimal ingresos, BigDecimal egresos, BigDecimal diferencia) {}
    public record Categoria(String categoria, BigDecimal monto, BigDecimal porcentaje) {}
    public record Distribucion(LocalDate desde, LocalDate hasta, BigDecimal totalEgresos, List<Categoria> categorias) {}

    private final ConsultaFinancieraRepository consultas;

    public ConsultaFinancieraController(ConsultaFinancieraRepository consultas) {
        this.consultas = consultas;
    }

    @GetMapping("/movimientos")
    public Movimientos movimientos(Principal usuario, @RequestParam(required = false) String desde,
                                   @RequestParam(required = false) String hasta) {
        var rango = RangoFechas.de(desde, hasta);
        var filas = consultas.movimientos(usuario.getName(), rango);
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal egresos = BigDecimal.ZERO;
        for (var movimiento : filas) {
            if ("INGRESO".equals(movimiento.tipo())) {
                ingresos = ingresos.add(movimiento.monto());
            } else {
                egresos = egresos.add(movimiento.monto());
            }
        }
        return new Movimientos(rango.desde(), rango.hasta(), filas, ingresos, egresos, ingresos.subtract(egresos));
    }

    @GetMapping("/dashboard/resumen")
    public Resumen resumen(Principal usuario, @RequestParam(required = false) String desde,
                           @RequestParam(required = false) String hasta) {
        var rango = RangoFechas.de(desde, hasta);
        var total = consultas.resumen(usuario.getName(), rango);
        return new Resumen(rango.desde(), rango.hasta(), total.ingresos(), total.egresos(),
                total.ingresos().subtract(total.egresos()));
    }

    @GetMapping("/dashboard/categorias")
    public Distribucion categorias(Principal usuario, @RequestParam(required = false) String desde,
                                   @RequestParam(required = false) String hasta) {
        var rango = RangoFechas.de(desde, hasta);
        var filas = consultas.gastosPorCategoria(usuario.getName(), rango);
        var total = filas.stream().map(GastoCategoria::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        var categorias = filas.stream().map(f -> new Categoria(f.categoria(), f.monto(),
                total.signum() == 0 ? BigDecimal.ZERO : f.monto().movePointRight(2)
                        .divide(total, 2, RoundingMode.HALF_UP))).toList();
        return new Distribucion(rango.desde(), rango.hasta(), total, categorias);
    }
}
