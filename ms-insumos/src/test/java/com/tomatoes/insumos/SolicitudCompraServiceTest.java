package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.SolicitudCompraRequest;
import com.tomatoes.insumos.Entidades.Estado;
import com.tomatoes.insumos.Entidades.EstadoSolicitudCompra;
import com.tomatoes.insumos.Entidades.Insumo;
import com.tomatoes.insumos.Entidades.Proveedor;
import com.tomatoes.insumos.Entidades.SolicitudCompra;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Repositorio.InsumoRepository;
import com.tomatoes.insumos.Repositorio.ProveedorRepository;
import com.tomatoes.insumos.Repositorio.SolicitudCompraRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import com.tomatoes.insumos.Servicio.MovimientoService;
import com.tomatoes.insumos.Servicio.SolicitudCompraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SolicitudCompraServiceTest {

    @Mock SolicitudCompraRepository solicitudes;
    @Mock InsumoRepository insumos;
    @Mock ProveedorRepository proveedores;
    @Mock MovimientoService movimientos;
    @InjectMocks SolicitudCompraService servicio;

    private Insumo insumo;
    private Proveedor proveedor;
    private final UsuarioAutenticado usuario =
            new UsuarioAutenticado("u1", "compras@tomatoes.com", "Analista", "ANALISTA_COMPRAS", "token");

    @BeforeEach
    void preparar() {
        insumo = new Insumo();
        insumo.setId("i1");
        insumo.setNombre("Urea");
        insumo.setEstado(Estado.ACTIVO);
        insumo.setStockActual(5);
        insumo.setStockMinimo(5);

        proveedor = new Proveedor();
        proveedor.setId("p1");
        proveedor.setNombre("Agro proveedor");
    }

    @Test
    void creaSolicitudAlLlegarExactamenteAlStockMinimo() {
        when(insumos.findById("i1")).thenReturn(Optional.of(insumo));
        when(proveedores.findById("p1")).thenReturn(Optional.of(proveedor));
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var solicitud = servicio.crear(new SolicitudCompraRequest("i1", 10.0, "p1"), usuario);

        assertEquals(EstadoSolicitudCompra.SOLICITADA, solicitud.getEstado());
        assertEquals("Urea", solicitud.getInsumoNombre());
        assertEquals("Agro proveedor", solicitud.getProveedorNombre());
        assertEquals("u1", solicitud.getSolicitanteId());
        assertNotNull(solicitud.getFechaSolicitud());
    }

    @Test
    void rechazaSolicitudSiElInsumoNoTieneStockBajo() {
        insumo.setStockActual(6);
        when(insumos.findById("i1")).thenReturn(Optional.of(insumo));

        assertThrows(NegocioException.class,
                () -> servicio.crear(new SolicitudCompraRequest("i1", 10.0, "p1"), usuario));

        verify(solicitudes, never()).save(any());
        verifyNoInteractions(proveedores);
    }

    @Test
    void rechazaInsumoInactivo() {
        insumo.setEstado(Estado.INACTIVO);
        when(insumos.findById("i1")).thenReturn(Optional.of(insumo));

        assertThrows(NegocioException.class,
                () -> servicio.crear(new SolicitudCompraRequest("i1", 10.0, "p1"), usuario));

        verify(solicitudes, never()).save(any());
    }

    @Test
    void emiteUnaSolicitudPendiente() {
        var solicitud = solicitud(EstadoSolicitudCompra.SOLICITADA);
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(solicitud)).thenReturn(solicitud);

        assertEquals(EstadoSolicitudCompra.EMITIDA, servicio.emitir("s1").getEstado());
    }

    @Test
    void noPermiteEmitirUnaSolicitudYaRecibida() {
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud(EstadoSolicitudCompra.RECIBIDA)));

        assertThrows(NegocioException.class, () -> servicio.emitir("s1"));
        verify(solicitudes, never()).save(any());
    }

    @Test
    void cancelarSolicitudEmitida() {
        var solicitud = solicitud(EstadoSolicitudCompra.EMITIDA);
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(solicitud)).thenReturn(solicitud);

        assertEquals(EstadoSolicitudCompra.CANCELADA, servicio.cancelar("s1").getEstado());
    }

    @Test
    void recibirOrdenAumentaExistenciasUnaSolaVez() {
        var solicitud = solicitud(EstadoSolicitudCompra.EMITIDA);
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(solicitud)).thenReturn(solicitud);

        assertEquals(EstadoSolicitudCompra.RECIBIDA, servicio.recibir("s1", usuario).getEstado());
        verify(movimientos).entradaOrden(solicitud, usuario);

        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        assertThrows(NegocioException.class, () -> servicio.recibir("s1", usuario));
        verify(movimientos, times(1)).entradaOrden(any(), any());
    }

    private SolicitudCompra solicitud(EstadoSolicitudCompra estado) {
        SolicitudCompra solicitud = new SolicitudCompra();
        solicitud.setId("s1");
        solicitud.setInsumoId("i1");
        solicitud.setCantidad(10);
        solicitud.setEstado(estado);
        return solicitud;
    }
}
