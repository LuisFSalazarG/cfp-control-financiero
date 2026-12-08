package com.cfp.controlfinanciero.dto;

import java.math.BigDecimal;

public record EstadoCategoria(String categoria, long montoLimite, long gastado,
                              BigDecimal porcentajeGastado, Integer alertaNivel) {}
