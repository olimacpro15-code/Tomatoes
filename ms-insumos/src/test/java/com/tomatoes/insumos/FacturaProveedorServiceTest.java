package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.FacturaProveedorRequest;
import com.tomatoes.insumos.Dto.PagoFacturaRequest;
import com.tomatoes.insumos.Entidades.EstadoFactura;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Repositorio.FacturaProveedorRepository;
import com.tomatoes.insumos.Repositorio.SolicitudCompraRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import com.tomatoes.insumos.Servicio.FacturaProveedorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacturaProveedorServiceTest {

    @Mock FacturaProveedorRepository facturas;
    @Mock SolicitudCompraRepository solicitudes;
    @Mock MongoTemplate mongo;
    @InjectMocks FacturaProveedorService servicio;

    private final UsuarioAutenticado contador =
            new UsuarioAutenticado("c1", "contador@tomatoes.com", "Contador", "CONTADOR", "token");

    @Test
    void registraFacturaSoloParaOrdenRecibida() {
        SolicitudCompra orden = orden(EstadoSolicitudCompra.RECIBIDA);
        when(solicitudes.findById("o1")).thenReturn(Optional.of(orden));
        when(facturas.existsByProveedorIdAndNumeroFacturaIgnoreCase("p1", "FAC-42")).thenReturn(false);
        when(facturas.save(any(FacturaProveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        FacturaProveedor factura = servicio.crear(
                new FacturaProveedorRequest("o1", "FAC-42", LocalDate.of(2026, 11, 20), new BigDecimal("125000")),
                contador);

        assertEquals("p1", factura.getProveedorId());
        assertEquals(new BigDecimal("125000"), factura.getMonto());
        assertEquals("c1", factura.getContadorId());
    }

    @Test
    void rechazaFacturaDeOrdenNoRecibida() {
        when(solicitudes.findById("o1")).thenReturn(Optional.of(orden(EstadoSolicitudCompra.EMITIDA)));

        assertThrows(NegocioException.class, () -> servicio.crear(
                new FacturaProveedorRequest("o1", "FAC-42", LocalDate.now(), BigDecimal.TEN), contador));
        verify(facturas, never()).save(any());
    }

    @Test
    void rechazaReferenciaDuplicadaParaProveedor() {
        when(solicitudes.findById("o1")).thenReturn(Optional.of(orden(EstadoSolicitudCompra.RECIBIDA)));
        when(facturas.existsByProveedorIdAndNumeroFacturaIgnoreCase("p1", "FAC-42")).thenReturn(true);

        assertThrows(NegocioException.class, () -> servicio.crear(
                new FacturaProveedorRequest("o1", "FAC-42", LocalDate.now(), BigDecimal.TEN), contador));
        verify(facturas, never()).save(any());
    }

    @Test
    void registraPagoCompletoYActualizaCuentasPorPagar() {
        FacturaProveedor factura = new FacturaProveedor();
        factura.setId("f1");
        factura.setMonto(new BigDecimal("125000"));
        factura.setEstado(EstadoFactura.PENDIENTE);
        when(facturas.findById("f1")).thenReturn(Optional.of(factura));
        when(mongo.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class),
                eq(FacturaProveedor.class))).thenAnswer(inv -> {
            factura.setEstado(EstadoFactura.PAGADA);
            factura.setFechaPago(LocalDate.of(2026, 11, 25));
            factura.setMetodoPago("Transferencia");
            factura.setReferenciaPago("TRX-9");
            factura.setPagadoPorId("c1");
            factura.setPagadoPorNombre("Contador");
            return factura;
        });
        when(facturas.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(factura));

        FacturaProveedor pagada = servicio.registrarPago("f1",
                new PagoFacturaRequest(LocalDate.of(2026, 11, 25), "Transferencia", "TRX-9"), contador);

        assertEquals(EstadoFactura.PAGADA, pagada.getEstado());
        assertEquals(LocalDate.of(2026, 11, 25), pagada.getFechaPago());
        assertEquals("Transferencia", pagada.getMetodoPago());
        assertEquals("TRX-9", pagada.getReferenciaPago());
        assertEquals("c1", pagada.getPagadoPorId());
        assertEquals(BigDecimal.ZERO, servicio.resumenCuentasPorPagar().totalPendiente());
    }

    @Test
    void rechazaPagarDosVecesLaMismaFactura() {
        FacturaProveedor factura = new FacturaProveedor();
        factura.setId("f1");
        factura.setEstado(EstadoFactura.PAGADA);
        when(facturas.findById("f1")).thenReturn(Optional.of(factura));

        assertThrows(NegocioException.class, () -> servicio.registrarPago("f1",
                new PagoFacturaRequest(LocalDate.now(), "Efectivo", "REC-1"), contador));
        verify(facturas, never()).save(any());
    }

    @Test
    void calculaCuentasPorPagarSoloConFacturasPendientes() {
        FacturaProveedor pendiente = new FacturaProveedor();
        pendiente.setMonto(new BigDecimal("120.50"));
        pendiente.setEstado(EstadoFactura.PENDIENTE);
        FacturaProveedor pagada = new FacturaProveedor();
        pagada.setMonto(new BigDecimal("80.00"));
        pagada.setEstado(EstadoFactura.PAGADA);
        when(facturas.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(pendiente, pagada));

        var resumen = servicio.resumenCuentasPorPagar();

        assertEquals(1, resumen.facturasPendientes());
        assertEquals(new BigDecimal("120.50"), resumen.totalPendiente());
    }

    private SolicitudCompra orden(EstadoSolicitudCompra estado) {
        SolicitudCompra orden = new SolicitudCompra();
        orden.setId("o1");
        orden.setProveedorId("p1");
        orden.setProveedorNombre("Proveedor");
        orden.setEstado(estado);
        return orden;
    }
}
