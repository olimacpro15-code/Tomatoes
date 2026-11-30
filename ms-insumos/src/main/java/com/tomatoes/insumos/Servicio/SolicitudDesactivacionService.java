package com.tomatoes.insumos.Servicio;

import com.tomatoes.insumos.Dto.DecisionDesactivacionRequest;
import com.tomatoes.insumos.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.insumos.Entidades.Estado;
import com.tomatoes.insumos.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.insumos.Entidades.Insumo;
import com.tomatoes.insumos.Entidades.Proveedor;
import com.tomatoes.insumos.Entidades.SolicitudDesactivacion;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Excepciones.NoEncontradoException;
import com.tomatoes.insumos.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SolicitudDesactivacionService {

    private final SolicitudDesactivacionRepository solicitudes;
    private final InsumoService insumos;
    private final ProveedorService proveedores;

    public SolicitudDesactivacionService(SolicitudDesactivacionRepository solicitudes,
                                         InsumoService insumos, ProveedorService proveedores) {
        this.solicitudes = solicitudes;
        this.insumos = insumos;
        this.proveedores = proveedores;
    }

    public List<SolicitudDesactivacion> listar(EstadoSolicitudDesactivacion estado) {
        return estado == null ? solicitudes.findAll() : solicitudes.findAllByEstadoOrderByFechaSolicitudDesc(estado);
    }

    public SolicitudDesactivacion solicitar(SolicitudDesactivacionRequest request, UsuarioAutenticado solicitante) {
        if (!"BODEGA".equals(solicitante.rol())) {
            throw new NegocioException("Solo Bodega puede solicitar la desactivación de insumos o proveedores.");
        }
        String nombre;
        switch (request.tipoEntidad()) {
            case "INSUMO" -> {
                Insumo insumo = insumos.obtener(request.entidadId());
                if (insumo.getEstado() != Estado.ACTIVO) throw new NegocioException("El insumo ya está inactivo.");
                nombre = insumo.getNombre();
            }
            case "PROVEEDOR" -> {
                Proveedor proveedor = proveedores.obtener(request.entidadId());
                if (proveedor.getEstado() != null && proveedor.getEstado() != Estado.ACTIVO) {
                    throw new NegocioException("El proveedor ya está inactivo.");
                }
                nombre = proveedor.getNombre();
            }
            default -> throw new NegocioException("El tipo de entidad no corresponde al servicio de insumos.");
        }
        if (solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                request.tipoEntidad(), request.entidadId(), EstadoSolicitudDesactivacion.PENDIENTE).isPresent()) {
            throw new NegocioException("Ya existe una solicitud pendiente para esta entidad.");
        }
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setTipoEntidad(request.tipoEntidad());
        solicitud.setEntidadId(request.entidadId());
        solicitud.setEntidadNombre(nombre);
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
            switch (solicitud.getTipoEntidad()) {
                case "INSUMO" -> insumos.cambiarEstado(solicitud.getEntidadId(), Estado.INACTIVO);
                case "PROVEEDOR" -> proveedores.desactivar(solicitud.getEntidadId());
                default -> throw new NegocioException("El tipo de entidad de la solicitud no es válido.");
            }
        }
        solicitud.setEstado(request.estado());
        solicitud.setRevisorId(administrador.id());
        solicitud.setRevisorNombre(administrador.nombre());
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setObservacionRevision(request.observacion());
        return solicitudes.save(solicitud);
    }
}
