package com.tomatoes.empleados.Repositorio;

import com.tomatoes.empleados.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.empleados.Entidades.SolicitudDesactivacion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudDesactivacionRepository extends MongoRepository<SolicitudDesactivacion, String> {
    List<SolicitudDesactivacion> findAllByEstadoOrderByFechaSolicitudDesc(EstadoSolicitudDesactivacion estado);
    Optional<SolicitudDesactivacion> findFirstByTipoEntidadAndEntidadIdAndEstado(
            String tipoEntidad, String entidadId, EstadoSolicitudDesactivacion estado);
}
