package com.tomatoes.cosechas.Servicio;

import com.tomatoes.cosechas.Dto.DecisionDesactivacionRequest;
import com.tomatoes.cosechas.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.cosechas.Entidades.Estado;
import com.tomatoes.cosechas.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Entidades.SolicitudDesactivacion;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Excepciones.NoEncontradoException;
import com.tomatoes.cosechas.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SolicitudDesactivacionService {

    private final SolicitudDesactivacionRepository solicitudes;
    private final LoteService lotes;

    public SolicitudDesactivacionService(SolicitudDesactivacionRepository solicitudes, LoteService lotes) {
        this.solicitudes = solicitudes;
        this.lotes = lotes;
    }

    public List<SolicitudDesactivacion> listar(EstadoSolicitudDesactivacion estado) {
        return estado == null ? solicitudes.findAll() : solicitudes.findAllByEstadoOrderByFechaSolicitudDesc(estado);
    }

    public SolicitudDesactivacion solicitar(SolicitudDesactivacionRequest request, UsuarioAutenticado solicitante) {
        if (!"LOTE".equals(request.tipoEntidad()) || !"SUPERVISOR".equals(solicitante.rol())) {
            throw new NegocioException("Solo el Supervisor puede solicitar la desactivación de un lote.");
        }
        Lote lote = lotes.obtener(request.entidadId());
        if (lote.getEstado() != Estado.ACTIVO) {
            throw new NegocioException("El lote ya está inactivo.");
        }
        if (solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                "LOTE", lote.getId(), EstadoSolicitudDesactivacion.PENDIENTE).isPresent()) {
            throw new NegocioException("Ya existe una solicitud pendiente para este lote.");
        }
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setTipoEntidad("LOTE");
        solicitud.setEntidadId(lote.getId());
        solicitud.setEntidadNombre(lote.getNombre());
        solicitud.setMotivo(request.motivo().trim());
        solicitud.setEstado(EstadoSolicitudDesactivacion.PENDIENTE);
        solicitud.setSolicitanteId(solicitante.id());
        solicitud.setSolicitanteNombre(solicitante.nombre());
        solicitud.setFechaSolicitud(LocalDateTime.now());
        return solicitudes.save(solicitud);
    }

    public SolicitudDesactivacion decidir(String id, DecisionDesactivacionRequest request,
                                          UsuarioAutenticado administrador) {
        if (!"ADMINISTRADOR".equals(administrador.rol())) {
            throw new NegocioException("Solo un Administrador puede resolver solicitudes de desactivación.");
        }
        if (request.estado() == EstadoSolicitudDesactivacion.PENDIENTE) {
            throw new NegocioException("La decisión debe aprobar o rechazar la solicitud.");
        }
        SolicitudDesactivacion solicitud = solicitudes.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la solicitud de desactivación."));
        if (solicitud.getEstado() != EstadoSolicitudDesactivacion.PENDIENTE) {
            throw new NegocioException("La solicitud ya fue resuelta.");
        }
        if (solicitud.getSolicitanteId().equals(administrador.id())) {
            throw new NegocioException("Otro Administrador debe resolver esta solicitud.");
        }
        if (request.estado() == EstadoSolicitudDesactivacion.APROBADA) {
            lotes.desactivar(solicitud.getEntidadId());
        }
        solicitud.setEstado(request.estado());
        solicitud.setRevisorId(administrador.id());
        solicitud.setRevisorNombre(administrador.nombre());
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setObservacionRevision(request.observacion());
        return solicitudes.save(solicitud);
    }
}
