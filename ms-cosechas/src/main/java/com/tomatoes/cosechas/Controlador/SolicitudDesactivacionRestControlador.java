package com.tomatoes.cosechas.Controlador;

import com.tomatoes.cosechas.Dto.DecisionDesactivacionRequest;
import com.tomatoes.cosechas.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.cosechas.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.cosechas.Entidades.SolicitudDesactivacion;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import com.tomatoes.cosechas.Servicio.SolicitudDesactivacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/desactivaciones")
public class SolicitudDesactivacionRestControlador {

    private final SolicitudDesactivacionService servicio;

    public SolicitudDesactivacionRestControlador(SolicitudDesactivacionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<SolicitudDesactivacion> listar(@RequestParam(required = false) EstadoSolicitudDesactivacion estado) {
        return servicio.listar(estado);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPERVISOR')")
    public SolicitudDesactivacion solicitar(@Valid @RequestBody SolicitudDesactivacionRequest request,
                                            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.solicitar(request, usuario);
    }

    @PutMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public SolicitudDesactivacion decidir(@PathVariable String id,
                                          @Valid @RequestBody DecisionDesactivacionRequest request,
                                          @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.decidir(id, request, usuario);
    }
}
