package com.tomatoes.insumos.Repositorio;

import com.tomatoes.insumos.Entidades.FacturaProveedor;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FacturaProveedorRepository extends MongoRepository<FacturaProveedor, String> {
    boolean existsByProveedorIdAndNumeroFacturaIgnoreCase(String proveedorId, String numeroFactura);
}
