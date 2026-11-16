package com.tomatoes.empleados.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TarifaHoraRequest(
        @NotNull(message = "La tarifa por hora es obligatoria")
        @DecimalMin(value = "0.0", message = "La tarifa por hora no puede ser negativa")
        BigDecimal tarifaHora) {}
