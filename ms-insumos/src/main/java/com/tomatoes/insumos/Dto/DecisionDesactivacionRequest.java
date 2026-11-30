package com.tomatoes.insumos.Dto;

import com.tomatoes.insumos.Entidades.EstadoSolicitudDesactivacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionDesactivacionRequest(
        @NotNull EstadoSolicitudDesactivacion estado,
        @Size(max = 500) String observacion) {}
