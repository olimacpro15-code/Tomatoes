package com.tomatoes.insumos.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PagoFacturaRequest(
        @NotNull LocalDate fechaPago,
        @NotBlank @Size(max = 60) String metodoPago,
        @NotBlank @Size(max = 100) String referenciaPago) {}
