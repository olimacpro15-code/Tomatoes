package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.DecisionDesactivacionRequest;
import com.tomatoes.insumos.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.insumos.Entidades.Estado;
import com.tomatoes.insumos.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.insumos.Entidades.Insumo;
import com.tomatoes.insumos.Entidades.SolicitudDesactivacion;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.insumos.Seguridad.UsuarioAutenticado;
import com.tomatoes.insumos.Servicio.InsumoService;
import com.tomatoes.insumos.Servicio.ProveedorService;
import com.tomatoes.insumos.Servicio.SolicitudDesactivacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SolicitudDesactivacionServiceTest {

    @Mock SolicitudDesactivacionRepository solicitudes;
    @Mock InsumoService insumos;
    @Mock ProveedorService proveedores;
    @InjectMocks SolicitudDesactivacionService servicio;

    private final UsuarioAutenticado bodega =
            new UsuarioAutenticado("b1", "bodega@tomatoes.com", "Bodega", "BODEGA", "token");
    private final UsuarioAutenticado administrador =
            new UsuarioAutenticado("a1", "admin@tomatoes.com", "Admin", "ADMINISTRADOR", "token");

    @Test
    void creaSolicitudSinDesactivarElInsumoHastaQueSeApruebe() {
        Insumo insumo = new Insumo();
        insumo.setId("i1");
        insumo.setNombre("Urea");
        insumo.setEstado(Estado.ACTIVO);
        when(insumos.obtener("i1")).thenReturn(insumo);
        when(solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                "INSUMO", "i1", EstadoSolicitudDesactivacion.PENDIENTE)).thenReturn(Optional.empty());
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SolicitudDesactivacion solicitud = servicio.solicitar(
                new SolicitudDesactivacionRequest("INSUMO", "i1", "Fin de uso"), bodega);

        assertEquals(EstadoSolicitudDesactivacion.PENDIENTE, solicitud.getEstado());
        assertEquals(Estado.ACTIVO, insumo.getEstado());
        verify(insumos, never()).cambiarEstado(any(), any());
    }

    @Test
    void aprobacionDeOtroAdministradorDesactivaElInsumo() {
        SolicitudDesactivacion solicitud = pendiente();
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(insumos.cambiarEstado("i1", Estado.INACTIVO)).thenReturn(new Insumo());

        SolicitudDesactivacion resuelta = servicio.decidir("s1",
                new DecisionDesactivacionRequest(EstadoSolicitudDesactivacion.APROBADA, null), administrador);

        assertEquals(EstadoSolicitudDesactivacion.APROBADA, resuelta.getEstado());
        verify(insumos).cambiarEstado("i1", Estado.INACTIVO);
    }

    @Test
    void soloBodegaPuedeSolicitarUnaDesactivacion() {
        UsuarioAutenticado supervisor =
                new UsuarioAutenticado("s1", "supervisor@tomatoes.com", "Supervisor", "SUPERVISOR", "token");

        assertThrows(NegocioException.class, () -> servicio.solicitar(
                new SolicitudDesactivacionRequest("INSUMO", "i1", "Motivo"), supervisor));
        verifyNoInteractions(insumos, proveedores, solicitudes);
    }

    private SolicitudDesactivacion pendiente() {
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setId("s1");
        solicitud.setTipoEntidad("INSUMO");
        solicitud.setEntidadId("i1");
        solicitud.setEstado(EstadoSolicitudDesactivacion.PENDIENTE);
        solicitud.setSolicitanteId("b1");
        return solicitud;
    }
}
