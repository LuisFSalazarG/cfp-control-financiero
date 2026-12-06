package com.cfp.controlfinanciero.controller;

import com.cfp.controlfinanciero.domain.Gasto;
import com.cfp.controlfinanciero.exception.BadRequestException;
import com.cfp.controlfinanciero.repository.LimiteCategoriaRepository;
import com.cfp.controlfinanciero.repository.LimiteCategoriaRepository.Limite;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.security.Principal;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/presupuestos/categorias")
public class LimiteCategoriaController {
    public record Solicitud(@NotBlank String categoria, JsonNode montoLimite) {}
    // La columna DECIMAL(15,2) admite trece dígitos enteros.
    private static final long MAXIMO_EN_PESOS = 9_999_999_999_999L;
    private final LimiteCategoriaRepository limites;

    public LimiteCategoriaController(LimiteCategoriaRepository limites) {
        this.limites = limites;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Limite definir(Principal usuario, @Valid @RequestBody Solicitud solicitud) {
        JsonNode monto = solicitud.montoLimite();
        if (monto == null || !monto.isIntegralNumber() || !monto.canConvertToLong()
                || monto.longValue() <= 0 || monto.longValue() > MAXIMO_EN_PESOS) {
            throw new BadRequestException("El límite debe ser un entero positivo de hasta 13 dígitos");
        }
        return limites.guardar(usuario.getName(), solicitud.categoria().strip().toUpperCase(Locale.ROOT),
                monto.longValue(), YearMonth.now(Gasto.ZONA_HORARIA));
    }

    @GetMapping
    public List<Limite> listar(Principal usuario) {
        return limites.listar(usuario.getName(), YearMonth.now(Gasto.ZONA_HORARIA));
    }
}
