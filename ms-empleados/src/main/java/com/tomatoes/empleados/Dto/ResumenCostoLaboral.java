package com.tomatoes.empleados.Dto;

import java.math.BigDecimal;

public record ResumenCostoLaboral(
        String empleadoId,
        String empleado,
        double totalHoras,
        int jornadas,
        BigDecimal tarifaHoraVigente,
        BigDecimal costoTotal) {}
