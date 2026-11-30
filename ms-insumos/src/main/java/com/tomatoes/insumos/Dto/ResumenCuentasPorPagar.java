package com.tomatoes.insumos.Dto;

import java.math.BigDecimal;

public record ResumenCuentasPorPagar(int facturasPendientes, BigDecimal totalPendiente) {}
