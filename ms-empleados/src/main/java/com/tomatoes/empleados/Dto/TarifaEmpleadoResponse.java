package com.tomatoes.empleados.Dto;

import java.math.BigDecimal;

public record TarifaEmpleadoResponse(String id, String nombre, String cargo, BigDecimal tarifaHora) {}
