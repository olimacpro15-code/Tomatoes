package com.tomatoes.empleados.Dto;

import com.tomatoes.empleados.Entidades.EstadoJornada;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RevisionJornadaRequest(
        @NotNull(message = "Debe indicar si aprueba o rechaza la jornada") EstadoJornada estado,
        @Size(max = 300, message = "La observación admite máximo 300 caracteres") String observacion) {}
