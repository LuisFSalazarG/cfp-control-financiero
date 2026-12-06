package com.cfp.controlfinanciero.dto;

import java.math.BigDecimal;

public record EstadoCategoria(String categoria, BigDecimal montoLimite, long gastado,
                              BigDecimal porcentajeGastado, Integer alertaNivel) {}
