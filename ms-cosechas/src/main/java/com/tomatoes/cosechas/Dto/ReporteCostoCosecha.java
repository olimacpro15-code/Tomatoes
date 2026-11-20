package com.tomatoes.cosechas.Dto;

import java.time.LocalDate;

public record ReporteCostoCosecha(
        String cosechaId,
        String loteId,
        String lote,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Double cantidadKg,
        double costoInsumos) {}
