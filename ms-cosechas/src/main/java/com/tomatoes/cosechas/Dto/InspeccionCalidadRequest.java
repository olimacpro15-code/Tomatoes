package com.tomatoes.cosechas.Dto;

import com.tomatoes.cosechas.Entidades.Calidad;
import com.tomatoes.cosechas.Entidades.EstadoInspeccion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InspeccionCalidadRequest(
        @NotNull(message = "Debe indicar la clasificación de calidad") Calidad calidad,
        @NotNull(message = "Debe aprobar o rechazar la inspección") EstadoInspeccion estado,
        @Size(max = 500, message = "La observación admite máximo 500 caracteres") String observacion) {}
