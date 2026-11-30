package com.tomatoes.insumos.Servicio;

import com.tomatoes.insumos.Dto.FacturaProveedorRequest;
import com.tomatoes.insumos.Dto.PagoFacturaRequest;
import com.tomatoes.insumos.Dto.ResumenCuentasPorPagar;
import com.tomatoes.insumos.Entidades.EstadoFactura;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Excepciones.NoEncontradoException;
import com.tomatoes.insumos.Repositorio.FacturaProveedorRepository;
import com.tomatoes.insumos.Repositorio.SolicitudCompraRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.List;

@Service
public class FacturaProveedorService {

    private final FacturaProveedorRepository facturas;
    private final SolicitudCompraRepository solicitudes;
    private final MongoTemplate mongo;

    public FacturaProveedorService(FacturaProveedorRepository facturas, SolicitudCompraRepository solicitudes,
                                  MongoTemplate mongo) {
        this.facturas = facturas;
        this.solicitudes = solicitudes;
        this.mongo = mongo;
    }

    public List<FacturaProveedor> listar() {
        return facturas.findAll(Sort.by(Sort.Direction.DESC, "fechaRegistro"));
    }

    public List<FacturaProveedor> cuentasPorPagar() {
        return facturas.findAll(Sort.by(Sort.Direction.ASC, "fechaFactura")).stream()
                .filter(f -> f.getEstado() == null || f.getEstado() == EstadoFactura.PENDIENTE)
                .toList();
    }

    public ResumenCuentasPorPagar resumenCuentasPorPagar() {
        List<FacturaProveedor> pendientes = cuentasPorPagar();
        BigDecimal total = pendientes.stream().map(FacturaProveedor::getMonto)
                .filter(monto -> monto != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ResumenCuentasPorPagar(pendientes.size(), total);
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
        factura.setEstado(EstadoFactura.PENDIENTE);
        factura.setContadorId(contador.id());
        factura.setContadorNombre(contador.nombre());
        factura.setFechaRegistro(LocalDateTime.now());
        return facturas.save(factura);
    }

    public FacturaProveedor registrarPago(String id, PagoFacturaRequest request, UsuarioAutenticado contador) {
        facturas.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la factura con id " + id));
        Query pendiente = Query.query(Criteria.where("id").is(id));
        pendiente.addCriteria(new Criteria().orOperator(
                Criteria.where("estado").is(EstadoFactura.PENDIENTE),
                Criteria.where("estado").exists(false),
                Criteria.where("estado").is(null)));
        Update pago = new Update()
                .set("estado", EstadoFactura.PAGADA)
                .set("fechaPago", request.fechaPago())
                .set("metodoPago", request.metodoPago().trim())
                .set("referenciaPago", request.referenciaPago().trim())
                .set("pagadoPorId", contador.id())
                .set("pagadoPorNombre", contador.nombre());
        FacturaProveedor pagada = mongo.findAndModify(pendiente, pago,
                FindAndModifyOptions.options().returnNew(true), FacturaProveedor.class);
        if (pagada == null) throw new NegocioException("La factura ya fue pagada.");
        return pagada;
    }
}
