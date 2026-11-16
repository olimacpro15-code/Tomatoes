package com.tomatoes.insumos.Servicio;

import com.tomatoes.insumos.Dto.SolicitudCompraRequest;
import com.tomatoes.insumos.Entidades.Estado;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Entidades.Insumo;
import com.tomatoes.insumos.Entidades.Proveedor;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Excepciones.NoEncontradoException;
import com.tomatoes.insumos.Repositorio.InsumoRepository;
import com.tomatoes.insumos.Repositorio.ProveedorRepository;
import com.tomatoes.insumos.Repositorio.SolicitudCompraRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SolicitudCompraService {

    private final SolicitudCompraRepository solicitudes;
    private final InsumoRepository insumos;
    private final ProveedorRepository proveedores;

    public SolicitudCompraService(SolicitudCompraRepository solicitudes, InsumoRepository insumos,
                                  ProveedorRepository proveedores) {
        this.solicitudes = solicitudes;
        this.insumos = insumos;
        this.proveedores = proveedores;
    }

    public List<SolicitudCompra> listar() {
        return solicitudes.findAll(Sort.by(Sort.Direction.DESC, "fechaSolicitud"));
    }

    public SolicitudCompra crear(SolicitudCompraRequest request, UsuarioAutenticado usuario) {
        Insumo insumo = insumos.findById(request.insumoId())
                .orElseThrow(() -> new NoEncontradoException("No existe el insumo con id " + request.insumoId()));
        if (insumo.getEstado() != Estado.ACTIVO) {
            throw new NegocioException("No se puede solicitar un insumo desactivado.");
        }
        if (insumo.getStockActual() > insumo.getStockMinimo()) {
            throw new NegocioException("El insumo no tiene stock bajo y no requiere una solicitud de compra.");
        }

        Proveedor proveedor = proveedores.findById(request.proveedorId())
                .orElseThrow(() -> new NoEncontradoException("No existe el proveedor con id " + request.proveedorId()));

        SolicitudCompra solicitud = new SolicitudCompra();
        solicitud.setInsumoId(insumo.getId());
        solicitud.setInsumoNombre(insumo.getNombre());
        solicitud.setCantidad(request.cantidad());
        solicitud.setProveedorId(proveedor.getId());
        solicitud.setProveedorNombre(proveedor.getNombre());
        solicitud.setEstado(EstadoSolicitudCompra.SOLICITADA);
        solicitud.setSolicitanteId(usuario.id());
        solicitud.setSolicitanteNombre(usuario.nombre());
        solicitud.setFechaSolicitud(LocalDateTime.now());
        return solicitudes.save(solicitud);
    }
}
