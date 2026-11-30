package com.tomatoes.cosechas;

import com.tomatoes.cosechas.Dto.DecisionDesactivacionRequest;
import com.tomatoes.cosechas.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.cosechas.Entidades.Estado;
import com.tomatoes.cosechas.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Entidades.SolicitudDesactivacion;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import com.tomatoes.cosechas.Servicio.LoteService;
import com.tomatoes.cosechas.Servicio.SolicitudDesactivacionService;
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
    @Mock LoteService lotes;
    @InjectMocks SolicitudDesactivacionService servicio;

    private final UsuarioAutenticado supervisor =
            new UsuarioAutenticado("s1", "supervisor@tomatoes.com", "Supervisor", "SUPERVISOR", "token");
    private final UsuarioAutenticado administrador =
            new UsuarioAutenticado("a1", "admin@tomatoes.com", "Admin", "ADMINISTRADOR", "token");

    @Test
    void creaSolicitudYConservaActivoElLoteMientrasEsPendiente() {
        Lote lote = new Lote();
        lote.setId("l1");
        lote.setNombre("Norte");
        lote.setEstado(Estado.ACTIVO);
        when(lotes.obtener("l1")).thenReturn(lote);
        when(solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                "LOTE", "l1", EstadoSolicitudDesactivacion.PENDIENTE)).thenReturn(Optional.empty());
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SolicitudDesactivacion solicitud = servicio.solicitar(
                new SolicitudDesactivacionRequest("LOTE", "l1", "Cambio de cultivo"), supervisor);

        assertEquals(EstadoSolicitudDesactivacion.PENDIENTE, solicitud.getEstado());
        assertEquals(Estado.ACTIVO, lote.getEstado());
        verify(lotes, never()).desactivar(any());
    }

    @Test
    void rechazaQueElSolicitanteSupervisorDecidaLaSolicitud() {
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setId("s1");
        solicitud.setTipoEntidad("LOTE");
        solicitud.setEntidadId("l1");
        solicitud.setEstado(EstadoSolicitudDesactivacion.PENDIENTE);
        solicitud.setSolicitanteId("s1");

        assertThrows(NegocioException.class, () -> servicio.decidir("s1",
                new DecisionDesactivacionRequest(EstadoSolicitudDesactivacion.APROBADA, null),
                new UsuarioAutenticado("s1", "supervisor@tomatoes.com", "Supervisor", "SUPERVISOR", "token")));
        verify(lotes, never()).desactivar(any());
    }

    @Test
    void administradorApruebaYDesactivaSoloDespuesDeLaRevision() {
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setId("s1");
        solicitud.setTipoEntidad("LOTE");
        solicitud.setEntidadId("l1");
        solicitud.setEstado(EstadoSolicitudDesactivacion.PENDIENTE);
        solicitud.setSolicitanteId("s1");
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(lotes.desactivar("l1")).thenReturn(new Lote());

        SolicitudDesactivacion resuelta = servicio.decidir("s1",
                new DecisionDesactivacionRequest(EstadoSolicitudDesactivacion.APROBADA, null), administrador);

        assertEquals(EstadoSolicitudDesactivacion.APROBADA, resuelta.getEstado());
        verify(lotes).desactivar("l1");
    }
}
