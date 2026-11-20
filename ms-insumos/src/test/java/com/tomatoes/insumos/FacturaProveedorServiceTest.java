package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.FacturaProveedorRequest;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacturaProveedorServiceTest {

    @Mock FacturaProveedorRepository facturas;
    @Mock SolicitudCompraRepository solicitudes;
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

    private SolicitudCompra orden(EstadoSolicitudCompra estado) {
        SolicitudCompra orden = new SolicitudCompra();
        orden.setId("o1");
        orden.setProveedorId("p1");
        orden.setProveedorNombre("Proveedor");
        orden.setEstado(estado);
        return orden;
    }
}
