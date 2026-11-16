package com.tomatoes.insumos.Repositorio;

import com.tomatoes.insumos.Entidades.SolicitudCompra;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SolicitudCompraRepository extends MongoRepository<SolicitudCompra, String> {}
