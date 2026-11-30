package com.tomatoes.cosechas.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VisitaTecnicaRequest(
        @NotBlank String loteId,
        String cosechaId,
        @NotNull LocalDate fecha,
        @NotBlank @Size(max = 2000) String hallazgos,
        @NotBlank @Size(max = 2000) String recomendaciones) {}
