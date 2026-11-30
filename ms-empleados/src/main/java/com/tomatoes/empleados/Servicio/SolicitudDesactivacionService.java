package com.tomatoes.empleados.Servicio;

import com.tomatoes.empleados.Dto.DecisionDesactivacionRequest;
import com.tomatoes.empleados.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.empleados.Entidades.Empleado;
import com.tomatoes.empleados.Entidades.Estado;
import com.tomatoes.empleados.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.empleados.Entidades.SolicitudDesactivacion;
import com.tomatoes.empleados.Excepciones.NegocioException;
import com.tomatoes.empleados.Excepciones.NoEncontradoException;
import com.tomatoes.empleados.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.empleados.Seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SolicitudDesactivacionService {

    private final SolicitudDesactivacionRepository solicitudes;
    private final EmpleadoService empleados;

    public SolicitudDesactivacionService(SolicitudDesactivacionRepository solicitudes, EmpleadoService empleados) {
        this.solicitudes = solicitudes;
        this.empleados = empleados;
    }

    public List<SolicitudDesactivacion> listar(EstadoSolicitudDesactivacion estado) {
        return estado == null ? solicitudes.findAll() : solicitudes.findAllByEstadoOrderByFechaSolicitudDesc(estado);
    }

    public SolicitudDesactivacion solicitar(SolicitudDesactivacionRequest request, UsuarioAutenticado solicitante) {
        if (!"EMPLEADO".equals(request.tipoEntidad()) || !"ADMINISTRADOR".equals(solicitante.rol())) {
            throw new NegocioException("Solo un Administrador puede solicitar la desactivación de un empleado.");
        }
        Empleado empleado = empleados.obtener(request.entidadId());
        if (empleado.getEstado() != Estado.ACTIVO) {
            throw new NegocioException("El empleado ya está inactivo.");
        }
        if (solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                request.tipoEntidad(), empleado.getId(), EstadoSolicitudDesactivacion.PENDIENTE).isPresent()) {
            throw new NegocioException("Ya existe una solicitud pendiente para este empleado.");
        }

        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setTipoEntidad(request.tipoEntidad());
        solicitud.setEntidadId(empleado.getId());
        solicitud.setEntidadNombre(empleado.getNombres() + " " + empleado.getApellidos());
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
            empleados.desactivar(solicitud.getEntidadId(), administrador.id());
        }
        solicitud.setEstado(request.estado());
        solicitud.setRevisorId(administrador.id());
        solicitud.setRevisorNombre(administrador.nombre());
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setObservacionRevision(request.observacion());
        return solicitudes.save(solicitud);
    }
}
