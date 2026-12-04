package com.cfp.controlfinanciero.controller;

import com.cfp.controlfinanciero.dto.RangoFechas;
import com.cfp.controlfinanciero.exception.BadRequestException;
import com.cfp.controlfinanciero.repository.IngresoRepository;
import com.cfp.controlfinanciero.repository.IngresoRepository.Ingreso;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingresos")
public class IngresoController {
    public record Solicitud(JsonNode monto, @NotNull LocalDate fecha, @Size(max = 200) String nota) {}

    private final IngresoRepository ingresos;

    public IngresoController(IngresoRepository ingresos) {
        this.ingresos = ingresos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ingreso registrar(Principal usuario, @Valid @RequestBody Solicitud solicitud) {
        JsonNode monto = solicitud.monto();
        if (monto == null || !monto.isIntegralNumber() || !monto.canConvertToLong() || monto.longValue() <= 0) {
            throw new BadRequestException("El monto debe ser un entero positivo en pesos");
        }
        return ingresos.registrar(usuario.getName(), monto.longValue(), solicitud.fecha(), solicitud.nota());
    }

    @GetMapping
    public List<Ingreso> listar(Principal usuario, @RequestParam(required = false) String desde,
                                @RequestParam(required = false) String hasta) {
        RangoFechas rango = RangoFechas.de(desde, hasta);
        return ingresos.listar(usuario.getName(), rango.desde(), rango.hasta());
    }
}
