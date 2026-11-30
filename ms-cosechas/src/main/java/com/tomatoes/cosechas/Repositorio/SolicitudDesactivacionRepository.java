package com.tomatoes.cosechas.Repositorio;

import com.tomatoes.cosechas.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.cosechas.Entidades.SolicitudDesactivacion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudDesactivacionRepository extends MongoRepository<SolicitudDesactivacion, String> {
    List<SolicitudDesactivacion> findAllByEstadoOrderByFechaSolicitudDesc(EstadoSolicitudDesactivacion estado);
    Optional<SolicitudDesactivacion> findFirstByTipoEntidadAndEntidadIdAndEstado(
            String tipoEntidad, String entidadId, EstadoSolicitudDesactivacion estado);
}
