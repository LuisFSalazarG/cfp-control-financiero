package com.cfp.controlfinanciero.service;

import com.cfp.controlfinanciero.domain.Usuario;
import com.cfp.controlfinanciero.dto.AlertaCategoriaDTO;
import com.cfp.controlfinanciero.dto.EstadoCategoria;
import com.cfp.controlfinanciero.repository.GastoRepository;
import com.cfp.controlfinanciero.repository.PresupuestoCategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultaAlertasCategoria {
    public record Resultado(List<EstadoCategoria> categorias, List<AlertaCategoriaDTO> alertas) {}

    private final PresupuestoCategoriaRepository presupuestos;
    private final GastoRepository gastos;

    public ConsultaAlertasCategoria(PresupuestoCategoriaRepository presupuestos, GastoRepository gastos) {
        this.presupuestos = presupuestos;
        this.gastos = gastos;
    }

    @Transactional(readOnly = true)
    public Resultado consultar(Usuario usuario, YearMonth mes) {
        List<EstadoCategoria> estados = new ArrayList<>();
        List<AlertaCategoriaDTO> alertas = new ArrayList<>();
        for (var limite : presupuestos.findByUsuarioAndAnioAndMesOrderByCategoriaCodigo(usuario, mes.getYear(), mes.getMonthValue())) {
            var categoria = limite.getCategoria();
            long total = gastos.sumMontoByUsuarioAndCategoriaAndFechaBetween(usuario, categoria, mes.atDay(1), mes.atEndOfMonth());
            estados.add(new EstadoCategoria(categoria.getCodigo(), limite.getMontoLimite().longValueExact(), total,
                    limite.porcentaje(total), limite.isAlertaEmitida() ? 70 : null));
            if (limite.isAlertaEmitida()) {
                alertas.add(AlertaCategoriaDTO.de(limite));
            }
        }
        return new Resultado(estados, alertas);
    }
}
