package com.tomatoes.insumos.Controlador;

import com.tomatoes.insumos.Dto.FacturaProveedorRequest;
import com.tomatoes.insumos.Dto.PagoFacturaRequest;
import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import com.tomatoes.insumos.Servicio.FacturaProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras/facturas")
@Tag(name = "Facturas", description = "Registro de facturas de proveedores")
@PreAuthorize("hasRole('CONTADOR')")
public class FacturaProveedorRestControlador {

    private final FacturaProveedorService servicio;

    public FacturaProveedorRestControlador(FacturaProveedorService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar facturas de proveedores")
    @GetMapping
    public List<FacturaProveedor> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Registrar factura de una orden recibida")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacturaProveedor crear(@Valid @RequestBody FacturaProveedorRequest request,
                                  @AuthenticationPrincipal UsuarioAutenticado contador) {
        return servicio.crear(request, contador);
    }

    @Operation(summary = "Registrar el pago completo de una factura pendiente")
    @PutMapping("/{id}/pago")
    public FacturaProveedor registrarPago(@PathVariable String id, @Valid @RequestBody PagoFacturaRequest request,
                                          @AuthenticationPrincipal UsuarioAutenticado contador) {
        return servicio.registrarPago(id, request, contador);
    }
}
