package com.tomatoes.empleados.Dto;

import com.tomatoes.empleados.Entidades.EstadoSolicitudDesactivacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionDesactivacionRequest(
        @NotNull EstadoSolicitudDesactivacion estado,
        @Size(max = 500) String observacion) {}
