package com.cfp.controlfinanciero.dto;

import com.cfp.controlfinanciero.exception.BadRequestException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public record RangoFechas(LocalDate desde, LocalDate hasta) {
    public static RangoFechas de(String desde, String hasta) {
        if (desde == null && hasta == null) {
            YearMonth mes = YearMonth.now();
            return new RangoFechas(mes.atDay(1), mes.atEndOfMonth());
        }
        if (desde == null || hasta == null) {
            throw new BadRequestException("Envíe desde y hasta juntos");
        }
        try {
            LocalDate inicio = LocalDate.parse(desde);
            LocalDate fin = LocalDate.parse(hasta);
            if (inicio.isAfter(fin)) {
                throw new BadRequestException("El rango de fechas no es válido");
            }
            return new RangoFechas(inicio, fin);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Las fechas deben usar el formato AAAA-MM-DD");
        }
    }
}
