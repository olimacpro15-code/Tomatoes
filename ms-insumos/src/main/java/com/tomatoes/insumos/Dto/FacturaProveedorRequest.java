package com.tomatoes.insumos.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FacturaProveedorRequest(
        @NotBlank(message = "Debe seleccionar una orden recibida") String ordenCompraId,
        @NotBlank(message = "El número de factura es obligatorio")
        @Size(max = 80, message = "El número de factura admite máximo 80 caracteres") String numeroFactura,
        @NotNull(message = "La fecha de factura es obligatoria") LocalDate fechaFactura,
        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero") BigDecimal monto) {}
