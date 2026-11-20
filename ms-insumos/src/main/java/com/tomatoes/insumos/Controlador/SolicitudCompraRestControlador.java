package com.tomatoes.insumos.Controlador;

import com.tomatoes.insumos.Dto.SolicitudCompraRequest;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import com.tomatoes.insumos.Servicio.SolicitudCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras/solicitudes")
@Tag(name = "Compras", description = "Órdenes de compra, seguimiento y recepción de insumos con stock bajo")
public class SolicitudCompraRestControlador {

    private final SolicitudCompraService servicio;

    public SolicitudCompraRestControlador(SolicitudCompraService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar solicitudes de compra")
    @GetMapping
    @PreAuthorize("hasAnyRole('ANALISTA_COMPRAS','BODEGA','ADMINISTRADOR','CONTADOR')")
    public List<SolicitudCompra> listar(@RequestParam(required = false) EstadoSolicitudCompra estado) {
        return servicio.listar(estado);
    }

    @Operation(summary = "Crear solicitud para un insumo activo con stock bajo")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ANALISTA_COMPRAS')")
    public SolicitudCompra crear(@Valid @RequestBody SolicitudCompraRequest request,
                                 @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.crear(request, usuario);
    }

    @Operation(summary = "Emitir una orden de compra")
    @PutMapping("/{id}/emitir")
    @PreAuthorize("hasRole('ANALISTA_COMPRAS')")
    public SolicitudCompra emitir(@PathVariable String id) {
        return servicio.emitir(id);
    }

    @Operation(summary = "Cancelar una orden de compra pendiente o emitida")
    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ANALISTA_COMPRAS')")
    public SolicitudCompra cancelar(@PathVariable String id) {
        return servicio.cancelar(id);
    }

    @Operation(summary = "Registrar la recepción de una orden y aumentar el stock")
    @PutMapping("/{id}/recibir")
    @PreAuthorize("hasRole('BODEGA')")
    public SolicitudCompra recibir(@PathVariable String id,
                                   @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.recibir(id, usuario);
    }
}
