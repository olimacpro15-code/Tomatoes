package com.tomatoes.cosechas.Dto;

import com.tomatoes.cosechas.Entidades.EstadoSolicitudDesactivacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionDesactivacionRequest(
        @NotNull EstadoSolicitudDesactivacion estado,
        @Size(max = 500) String observacion) {}
