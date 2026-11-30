package com.tomatoes.insumos.Entidades;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "facturas_proveedor")
@CompoundIndex(name = "uq_factura_proveedor_numero", def = "{'proveedorId': 1, 'numeroFactura': 1}", unique = true)
public class FacturaProveedor {
    @Id
    private String id;
    @Indexed
    private String proveedorId;
    private String proveedorNombre;
    @Indexed
    private String ordenCompraId;
    private String numeroFactura;
    private LocalDate fechaFactura;
    private BigDecimal monto;
    private EstadoFactura estado = EstadoFactura.PENDIENTE;
    private LocalDate fechaPago;
    private String metodoPago;
    private String referenciaPago;
    private String contadorId;
    private String contadorNombre;
    private String pagadoPorId;
    private String pagadoPorNombre;
    private LocalDateTime fechaRegistro;

    public FacturaProveedor() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProveedorId() { return proveedorId; }
    public void setProveedorId(String proveedorId) { this.proveedorId = proveedorId; }
    public String getProveedorNombre() { return proveedorNombre; }
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }
    public String getOrdenCompraId() { return ordenCompraId; }
    public void setOrdenCompraId(String ordenCompraId) { this.ordenCompraId = ordenCompraId; }
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }
    public LocalDate getFechaFactura() { return fechaFactura; }
    public void setFechaFactura(LocalDate fechaFactura) { this.fechaFactura = fechaFactura; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public EstadoFactura getEstado() { return estado; }
    public void setEstado(EstadoFactura estado) { this.estado = estado; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getReferenciaPago() { return referenciaPago; }
    public void setReferenciaPago(String referenciaPago) { this.referenciaPago = referenciaPago; }
    public String getContadorId() { return contadorId; }
    public void setContadorId(String contadorId) { this.contadorId = contadorId; }
    public String getContadorNombre() { return contadorNombre; }
    public void setContadorNombre(String contadorNombre) { this.contadorNombre = contadorNombre; }
    public String getPagadoPorId() { return pagadoPorId; }
    public void setPagadoPorId(String pagadoPorId) { this.pagadoPorId = pagadoPorId; }
    public String getPagadoPorNombre() { return pagadoPorNombre; }
    public void setPagadoPorNombre(String pagadoPorNombre) { this.pagadoPorNombre = pagadoPorNombre; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
