package com.tomatoes.empleados;

import com.tomatoes.empleados.Dto.DecisionDesactivacionRequest;
import com.tomatoes.empleados.Dto.SolicitudDesactivacionRequest;
import com.tomatoes.empleados.Entidades.Empleado;
import com.tomatoes.empleados.Entidades.Estado;
import com.tomatoes.empleados.Entidades.EstadoSolicitudDesactivacion;
import com.tomatoes.empleados.Entidades.SolicitudDesactivacion;
import com.tomatoes.empleados.Excepciones.NegocioException;
import com.tomatoes.empleados.Repositorio.SolicitudDesactivacionRepository;
import com.tomatoes.empleados.Seguridad.UsuarioAutenticado;
import com.tomatoes.empleados.Servicio.EmpleadoService;
import com.tomatoes.empleados.Servicio.SolicitudDesactivacionService;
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
    @Mock EmpleadoService empleados;
    @InjectMocks SolicitudDesactivacionService servicio;

    private final UsuarioAutenticado adminSolicitante =
            new UsuarioAutenticado("a1", "admin1@tomatoes.com", "Admin 1", "ADMINISTRADOR", "token");
    private final UsuarioAutenticado adminRevisor =
            new UsuarioAutenticado("a2", "admin2@tomatoes.com", "Admin 2", "ADMINISTRADOR", "token");

    @Test
    void noPermiteAlMismoAdministradorResolverSuSolicitud() {
        SolicitudDesactivacion solicitud = pendiente("a1");
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));

        assertThrows(NegocioException.class, () -> servicio.decidir("s1",
                new DecisionDesactivacionRequest(EstadoSolicitudDesactivacion.APROBADA, null), adminSolicitante));
        verify(empleados, never()).desactivar(any(), any());
        verify(solicitudes, never()).save(any());
    }

    @Test
    void segundoAdministradorApruebaYDesactivaElEmpleado() {
        SolicitudDesactivacion solicitud = pendiente("a1");
        when(solicitudes.findById("s1")).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(empleados.desactivar("e1", "a2")).thenReturn(new Empleado());

        SolicitudDesactivacion resuelta = servicio.decidir("s1",
                new DecisionDesactivacionRequest(EstadoSolicitudDesactivacion.APROBADA, "Validado"), adminRevisor);

        assertEquals(EstadoSolicitudDesactivacion.APROBADA, resuelta.getEstado());
        assertEquals("a2", resuelta.getRevisorId());
        verify(empleados).desactivar("e1", "a2");
    }

    @Test
    void dejaEmpleadoActivoMientrasLaSolicitudEstaPendiente() {
        Empleado empleado = new Empleado();
        empleado.setId("e1");
        empleado.setNombres("Ana");
        empleado.setApellidos("Rojas");
        empleado.setEstado(Estado.ACTIVO);
        when(empleados.obtener("e1")).thenReturn(empleado);
        when(solicitudes.findFirstByTipoEntidadAndEntidadIdAndEstado(
                "EMPLEADO", "e1", EstadoSolicitudDesactivacion.PENDIENTE)).thenReturn(Optional.empty());
        when(solicitudes.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SolicitudDesactivacion solicitud = servicio.solicitar(
                new SolicitudDesactivacionRequest("EMPLEADO", "e1", "Fin de contrato"), adminSolicitante);

        assertEquals(EstadoSolicitudDesactivacion.PENDIENTE, solicitud.getEstado());
        assertEquals(Estado.ACTIVO, empleado.getEstado());
        verify(empleados, never()).desactivar(any(), any());
    }

    private SolicitudDesactivacion pendiente(String solicitanteId) {
        SolicitudDesactivacion solicitud = new SolicitudDesactivacion();
        solicitud.setId("s1");
        solicitud.setTipoEntidad("EMPLEADO");
        solicitud.setEntidadId("e1");
        solicitud.setEstado(EstadoSolicitudDesactivacion.PENDIENTE);
        solicitud.setSolicitanteId(solicitanteId);
        return solicitud;
    }
}
