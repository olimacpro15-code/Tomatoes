package com.tomatoes.insumos.Servicio;

import com.tomatoes.insumos.Dto.FacturaProveedorRequest;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Excepciones.NoEncontradoException;
import com.tomatoes.insumos.Repositorio.FacturaProveedorRepository;
import com.tomatoes.insumos.Repositorio.SolicitudCompraRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.List;

@Service
public class FacturaProveedorService {

    private final FacturaProveedorRepository facturas;
    private final SolicitudCompraRepository solicitudes;

    public FacturaProveedorService(FacturaProveedorRepository facturas, SolicitudCompraRepository solicitudes) {
        this.facturas = facturas;
        this.solicitudes = solicitudes;
    }

    public List<FacturaProveedor> listar() {
        return facturas.findAll(Sort.by(Sort.Direction.DESC, "fechaRegistro"));
    }

    public FacturaProveedor crear(FacturaProveedorRequest request, UsuarioAutenticado contador) {
        SolicitudCompra orden = solicitudes.findById(request.ordenCompraId())
                .orElseThrow(() -> new NoEncontradoException("No existe la orden de compra seleccionada."));
        if (orden.getEstado() != EstadoSolicitudCompra.RECIBIDA) {
            throw new NegocioException("Solo se pueden registrar facturas de órdenes recibidas.");
        }
        String numero = request.numeroFactura().trim().toUpperCase(Locale.ROOT);
        if (facturas.existsByProveedorIdAndNumeroFacturaIgnoreCase(orden.getProveedorId(), numero)) {
            throw new NegocioException("Ya existe una factura con ese número para el proveedor.");
        }

        FacturaProveedor factura = new FacturaProveedor();
        factura.setProveedorId(orden.getProveedorId());
        factura.setProveedorNombre(orden.getProveedorNombre());
        factura.setOrdenCompraId(orden.getId());
        factura.setNumeroFactura(numero);
        factura.setFechaFactura(request.fechaFactura());
        factura.setMonto(request.monto());
        factura.setContadorId(contador.id());
        factura.setContadorNombre(contador.nombre());
        factura.setFechaRegistro(LocalDateTime.now());
        return facturas.save(factura);
    }
}
