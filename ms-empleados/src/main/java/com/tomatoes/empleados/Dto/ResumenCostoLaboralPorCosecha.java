package com.tomatoes.empleados.Dto;

import java.math.BigDecimal;

public record ResumenCostoLaboralPorCosecha(
        String cosechaId,
        double totalHoras,
        int jornadas,
        BigDecimal costoTotal) {}
