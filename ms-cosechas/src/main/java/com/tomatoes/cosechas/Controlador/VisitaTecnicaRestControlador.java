package com.tomatoes.cosechas.Controlador;

import com.tomatoes.cosechas.Dto.VisitaTecnicaRequest;
import com.tomatoes.cosechas.Entidades.VisitaTecnica;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import com.tomatoes.cosechas.Servicio.VisitaTecnicaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/visitas-tecnicas")
public class VisitaTecnicaRestControlador {

    private final VisitaTecnicaService servicio;

    public VisitaTecnicaRestControlador(VisitaTecnicaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('TECNICO_AGRONOMO','SUPERVISOR','GERENTE','ADMINISTRADOR')")
    public List<VisitaTecnica> listar(@RequestParam(required = false) String loteId,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(loteId, desde, hasta);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TECNICO_AGRONOMO')")
    public VisitaTecnica registrar(@Valid @RequestBody VisitaTecnicaRequest request,
                                   @AuthenticationPrincipal UsuarioAutenticado tecnico) {
        return servicio.registrar(request, tecnico);
    }
}
