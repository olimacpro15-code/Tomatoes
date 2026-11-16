package com.tomatoes.insumos.Controlador;

import com.tomatoes.insumos.Dto.SolicitudCompraRequest;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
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
@Tag(name = "Compras", description = "Solicitudes de compra de insumos con stock bajo")
public class SolicitudCompraRestControlador {

    private final SolicitudCompraService servicio;

    public SolicitudCompraRestControlador(SolicitudCompraService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar solicitudes de compra")
    @GetMapping
    @PreAuthorize("hasAnyRole('ANALISTA_COMPRAS','BODEGA','ADMINISTRADOR')")
    public List<SolicitudCompra> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Crear solicitud para un insumo activo con stock bajo")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ANALISTA_COMPRAS')")
    public SolicitudCompra crear(@Valid @RequestBody SolicitudCompraRequest request,
                                 @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.crear(request, usuario);
    }
}
