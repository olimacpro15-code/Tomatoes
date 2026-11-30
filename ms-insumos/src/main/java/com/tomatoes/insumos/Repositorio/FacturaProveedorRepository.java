package com.tomatoes.insumos.Repositorio;

import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Entidades.EstadoFactura;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FacturaProveedorRepository extends MongoRepository<FacturaProveedor, String> {
    boolean existsByProveedorIdAndNumeroFacturaIgnoreCase(String proveedorId, String numeroFactura);
    List<FacturaProveedor> findByEstadoOrderByFechaFacturaAsc(EstadoFactura estado);
}
