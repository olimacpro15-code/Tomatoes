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
    private final MovimientoService movimientos;

    public SolicitudCompraService(SolicitudCompraRepository solicitudes, InsumoRepository insumos,
                                  ProveedorRepository proveedores, MovimientoService movimientos) {
        this.solicitudes = solicitudes;
        this.insumos = insumos;
        this.proveedores = proveedores;
        this.movimientos = movimientos;
    }

    public List<SolicitudCompra> listar() {
        return solicitudes.findAll(Sort.by(Sort.Direction.DESC, "fechaSolicitud"));
    }

    public List<SolicitudCompra> listar(EstadoSolicitudCompra estado) {
        return listar().stream().filter(s -> estado == null || s.getEstado() == estado).toList();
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
        if (proveedor.getEstado() != null && proveedor.getEstado() != Estado.ACTIVO) {
            throw new NegocioException("No se puede solicitar una compra a un proveedor desactivado.");
        }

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

    public SolicitudCompra emitir(String id) {
        SolicitudCompra solicitud = obtener(id);
        exigirEstado(solicitud, EstadoSolicitudCompra.SOLICITADA, "Solo se pueden emitir solicitudes pendientes.");
        solicitud.setEstado(EstadoSolicitudCompra.EMITIDA);
        solicitud.setFechaEmision(LocalDateTime.now());
        return solicitudes.save(solicitud);
    }

    public SolicitudCompra cancelar(String id) {
        SolicitudCompra solicitud = obtener(id);
        if (solicitud.getEstado() != EstadoSolicitudCompra.SOLICITADA
                && solicitud.getEstado() != EstadoSolicitudCompra.EMITIDA) {
            throw new NegocioException("Solo se pueden cancelar solicitudes pendientes o emitidas.");
        }
        solicitud.setEstado(EstadoSolicitudCompra.CANCELADA);
        return solicitudes.save(solicitud);
    }

    public SolicitudCompra recibir(String id, UsuarioAutenticado usuario) {
        SolicitudCompra solicitud = obtener(id);
        exigirEstado(solicitud, EstadoSolicitudCompra.EMITIDA, "Solo se pueden recibir órdenes emitidas.");
        movimientos.entradaOrden(solicitud, usuario);
        solicitud.setEstado(EstadoSolicitudCompra.RECIBIDA);
        solicitud.setFechaRecepcion(LocalDateTime.now());
        solicitud.setReceptorId(usuario.id());
        solicitud.setReceptorNombre(usuario.nombre());
        return solicitudes.save(solicitud);
    }

    private SolicitudCompra obtener(String id) {
        return solicitudes.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la solicitud de compra con id " + id));
    }

    private void exigirEstado(SolicitudCompra solicitud, EstadoSolicitudCompra esperado, String mensaje) {
        if (solicitud.getEstado() != esperado) throw new NegocioException(mensaje);
    }
}
