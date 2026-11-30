package com.tomatoes.empleados.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudDesactivacionRequest(
        @NotBlank String tipoEntidad,
        @NotBlank String entidadId,
        @NotBlank @Size(max = 500) String motivo) {}
