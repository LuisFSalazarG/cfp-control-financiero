package com.cfp.controlfinanciero.dto;

import com.cfp.controlfinanciero.domain.PresupuestoCategoria;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlertaCategoriaDTO(String categoria, int nivel, String mensaje, String sugerencia,
                                BigDecimal porcentajeGastado, int mes, int anio, LocalDateTime fechaCreacion) {
    public static AlertaCategoriaDTO de(PresupuestoCategoria presupuesto) {
        var categoria = presupuesto.getCategoria();
        return new AlertaCategoriaDTO(categoria.getCodigo(), 70,
                "Alcanzaste el 70 % de tu presupuesto de " + categoria.getNombre() + ".",
                "Revisa los gastos previstos para esta categoría antes de hacer otra compra.",
                presupuesto.getPorcentajeEmision(), presupuesto.getMes(), presupuesto.getAnio(),
                presupuesto.getFechaEmision());
    }
}
