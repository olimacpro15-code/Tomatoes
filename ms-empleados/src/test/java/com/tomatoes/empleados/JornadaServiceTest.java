package com.tomatoes.empleados;

import com.tomatoes.empleados.Dto.RevisionJornadaRequest;
import com.tomatoes.empleados.Entidades.Empleado;
import com.tomatoes.empleados.Entidades.EstadoJornada;
import com.tomatoes.empleados.Entidades.Jornada;
import com.tomatoes.empleados.Excepciones.NegocioException;
import com.tomatoes.empleados.Repositorio.EmpleadoRepository;
import com.tomatoes.empleados.Repositorio.JornadaRepository;
import com.tomatoes.empleados.Seguridad.UsuarioAutenticado;
import com.tomatoes.empleados.Servicio.JornadaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JornadaServiceTest {

    @Mock JornadaRepository jornadas;
    @Mock EmpleadoRepository empleados;
    @InjectMocks JornadaService servicio;

    private final UsuarioAutenticado talento =
            new UsuarioAutenticado("t1", "talento@tomatoes.com", "Talento", "RESPONSABLE_TALENTO_HUMANO", "token");

    @Test
    void apruebaJornadaPendienteYRegistraRevisor() {
        Jornada jornada = jornada("j1", LocalDate.of(2026, 11, 10), 8, EstadoJornada.PENDIENTE);
        when(jornadas.findById("j1")).thenReturn(Optional.of(jornada));
        when(jornadas.save(jornada)).thenReturn(jornada);

        Jornada revisada = servicio.revisar("j1", new RevisionJornadaRequest(EstadoJornada.APROBADA, "Validada"), talento);

        assertEquals(EstadoJornada.APROBADA, revisada.getEstadoRevision());
        assertEquals("t1", revisada.getRevisorId());
        assertEquals("Validada", revisada.getObservacionRevision());
        assertNotNull(revisada.getFechaRevision());
    }

    @Test
    void noPermiteRevisarUnaJornadaYaDecidida() {
        Jornada jornada = jornada("j1", LocalDate.now(), 8, EstadoJornada.APROBADA);
        when(jornadas.findById("j1")).thenReturn(Optional.of(jornada));

        assertThrows(NegocioException.class, () ->
                servicio.revisar("j1", new RevisionJornadaRequest(EstadoJornada.RECHAZADA, null), talento));
        verify(jornadas, never()).save(any());
    }

    @Test
    void calculaCostosConJornadasAprobadasYTarifaVigente() {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        Jornada aprobada = jornada("j1", inicio, 8, EstadoJornada.APROBADA);
        Jornada pendiente = jornada("j2", inicio.plusDays(1), 5, EstadoJornada.PENDIENTE);
        Jornada fueraPeriodo = jornada("j3", inicio.minusDays(1), 7, EstadoJornada.APROBADA);
        when(jornadas.findAll(any(Sort.class))).thenReturn(List.of(aprobada, pendiente, fueraPeriodo));
        Empleado empleado = new Empleado();
        empleado.setId("e1");
        empleado.setNombres("Ana");
        empleado.setApellidos("Rojas");
        empleado.setTarifaHora(new BigDecimal("12500"));
        when(empleados.findAllById(any())).thenReturn(List.of(empleado));

        var reporte = servicio.reporteCostos(inicio, inicio.plusDays(2));

        assertEquals(1, reporte.size());
        assertEquals(8, reporte.get(0).totalHoras());
        assertEquals(new BigDecimal("100000.00"), reporte.get(0).costoTotal());
    }

    @Test
    void noCalculaCostoSiFaltaLaTarifaDelEmpleado() {
        Jornada aprobada = jornada("j1", LocalDate.now(), 8, EstadoJornada.APROBADA);
        when(jornadas.findAll(any(Sort.class))).thenReturn(List.of(aprobada));
        Empleado empleado = new Empleado();
        empleado.setId("e1");
        when(empleados.findAllById(any())).thenReturn(List.of(empleado));

        assertThrows(NegocioException.class, () -> servicio.reporteCostos(null, null));
    }

    private Jornada jornada(String id, LocalDate fecha, double horas, EstadoJornada estado) {
        Jornada jornada = new Jornada();
        jornada.setId(id);
        jornada.setEmpleadoId("e1");
        jornada.setFecha(fecha);
        jornada.setHoras(horas);
        jornada.setEstadoRevision(estado);
        return jornada;
    }
}
