package com.tomatoes.cosechas;

import com.tomatoes.cosechas.Dto.AsignacionRequest;
import com.tomatoes.cosechas.Dto.CosechaRequest;
import com.tomatoes.cosechas.Dto.EstadoCosechaRequest;
import com.tomatoes.cosechas.Dto.InspeccionCalidadRequest;
import com.tomatoes.cosechas.Entidades.Calidad;
import com.tomatoes.cosechas.Entidades.Cosecha;
import com.tomatoes.cosechas.Entidades.Estado;
import com.tomatoes.cosechas.Entidades.EstadoCosecha;
import com.tomatoes.cosechas.Entidades.EstadoInspeccion;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Repositorio.CosechaRepository;
import com.tomatoes.cosechas.Repositorio.LoteRepository;
import com.tomatoes.cosechas.Servicio.ClienteMicroservicios;
import com.tomatoes.cosechas.Servicio.CosechaService;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class CosechaServiceTest {

    @Mock CosechaRepository repo;
    @Mock LoteRepository lotes;
    @Mock ClienteMicroservicios clientes;
    @InjectMocks CosechaService servicio;

    private Cosecha cosecha;

    @BeforeEach
    void preparar() {
        cosecha = new Cosecha();
        cosecha.setId("c1");
        cosecha.setLoteId("l1");
        cosecha.setFechaInicio(LocalDate.now().minusDays(10));
        cosecha.setEstado(EstadoCosecha.EN_CURSO);
    }

    @Test
    void noSePuedeFinalizarSinCantidadCosechada() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        assertThrows(NegocioException.class,
                () -> servicio.cambiarEstado("c1", new EstadoCosechaRequest(EstadoCosecha.FINALIZADA, null, null, null)));
        verify(repo, never()).save(any());
    }

    @Test
    void noSePuedeRetrocederElEstado() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        assertThrows(NegocioException.class,
                () -> servicio.cambiarEstado("c1", new EstadoCosechaRequest(EstadoCosecha.PLANEADA, null, null, null)));
    }

    @Test
    void soloSeAsignanEmpleadosActivos() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        when(clientes.empleado("e1")).thenReturn(Map.of("estado", "INACTIVO", "nombres", "Ana", "apellidos", "Ruiz"));
        assertThrows(NegocioException.class, () -> servicio.asignarEmpleados("c1", new AsignacionRequest(List.of("e1"))));
        assertTrue(cosecha.getEmpleadosIds().isEmpty());
    }

    @Test
    void crearCosechaDeLoteActivoIniciaPlaneada() {
        Lote lote = new Lote();
        lote.setId("l1");
        lote.setNombre("Lote norte");
        lote.setEstado(Estado.ACTIVO);
        when(lotes.findById("l1")).thenReturn(Optional.of(lote));
        when(repo.save(any(Cosecha.class))).thenAnswer(inv -> inv.getArgument(0));
        LocalDate inicio = LocalDate.now();

        Cosecha creada = servicio.crear(new CosechaRequest("l1", inicio, inicio.plusDays(3)));

        assertEquals(EstadoCosecha.PLANEADA, creada.getEstado());
        assertEquals("l1", creada.getLoteId());
    }

    @Test
    void rechazaFechasDeCosechaIncoherentes() {
        Lote lote = new Lote();
        lote.setId("l1");
        lote.setEstado(Estado.ACTIVO);
        when(lotes.findById("l1")).thenReturn(Optional.of(lote));

        assertThrows(NegocioException.class, () -> servicio.crear(
                new CosechaRequest("l1", LocalDate.now(), LocalDate.now().minusDays(1))));

        verify(repo, never()).save(any());
    }

    @Test
    void finalizarGuardaProduccionYCalidad() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        cosecha.setEstadoInspeccion(EstadoInspeccion.APROBADA);
        cosecha.setCalidad(Calidad.PRIMERA);
        when(repo.save(cosecha)).thenReturn(cosecha);

        Cosecha finalizada = servicio.cambiarEstado("c1",
                new EstadoCosechaRequest(EstadoCosecha.FINALIZADA, 25.0, null, LocalDate.now()));

        assertEquals(25.0, finalizada.getCantidadKg());
        assertEquals(Calidad.PRIMERA, finalizada.getCalidad());
        assertEquals(EstadoCosecha.FINALIZADA, finalizada.getEstado());
    }

    @Test
    void noFinalizaCosechaSinInspeccionAprobada() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        cosecha.setCalidad(Calidad.PRIMERA);

        assertThrows(NegocioException.class, () -> servicio.cambiarEstado("c1",
                new EstadoCosechaRequest(EstadoCosecha.FINALIZADA, 25.0, null, LocalDate.now())));
        verify(repo, never()).save(any());
    }

    @Test
    void inspectorRegistraLaDecisionDeCalidad() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        when(repo.save(cosecha)).thenReturn(cosecha);
        UsuarioAutenticado inspector =
                new UsuarioAutenticado("q1", "calidad@tomatoes.com", "Inspector", "INSPECTOR_CALIDAD", "token");

        Cosecha revisada = servicio.inspeccionar("c1",
                new InspeccionCalidadRequest(Calidad.SEGUNDA, EstadoInspeccion.APROBADA, "Conforme"), inspector);

        assertEquals(EstadoInspeccion.APROBADA, revisada.getEstadoInspeccion());
        assertEquals(Calidad.SEGUNDA, revisada.getCalidad());
        assertEquals("q1", revisada.getInspectorId());
        assertEquals("Conforme", revisada.getObservacionCalidad());
        assertNotNull(revisada.getFechaInspeccion());
    }

    @Test
    void consumoRestExitosoGuardaSnapshotDeCostoPorConsumo() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        when(clientes.insumo("i1")).thenReturn(Map.of("nombre", "Urea", "costoUnitario", 2.5));
        when(repo.save(cosecha)).thenReturn(cosecha);

        Cosecha actualizada = servicio.registrarInsumo("c1", new com.tomatoes.cosechas.Dto.ConsumoRequest("i1", 4.0));

        verify(clientes).consumirInsumo("i1", 4.0, "c1");
        assertEquals(1, actualizada.getInsumosUsados().size());
        assertEquals(2.5, actualizada.getInsumosUsados().get(0).getCostoUnitario());
        assertEquals(10.0, actualizada.getInsumosUsados().get(0).getCantidad() * actualizada.getInsumosUsados().get(0).getCostoUnitario());
    }

    @Test
    void falloDeConsumoRemotoNoGuardaInsumoEnCosecha() {
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        when(clientes.insumo("i1")).thenReturn(Map.of("nombre", "Urea", "costoUnitario", 2.5));
        doThrow(new NegocioException("Stock insuficiente")).when(clientes).consumirInsumo("i1", 4.0, "c1");

        assertThrows(NegocioException.class,
                () -> servicio.registrarInsumo("c1", new com.tomatoes.cosechas.Dto.ConsumoRequest("i1", 4.0)));
        assertTrue(cosecha.getInsumosUsados().isEmpty());
        verify(repo, never()).save(any());
    }

    @Test
    void costoPorCosechaSumaCadaSnapshotDeConsumo() {
        when(repo.findAll()).thenReturn(List.of(cosecha));
        Lote lote = new Lote();
        lote.setId("l1");
        lote.setNombre("Norte");
        when(lotes.findAll()).thenReturn(List.of(lote));
        var primero = new com.tomatoes.cosechas.Entidades.InsumoUsado();
        primero.setInsumoId("i1");
        primero.setCantidad(2);
        primero.setCostoUnitario(3);
        var segundo = new com.tomatoes.cosechas.Entidades.InsumoUsado();
        segundo.setInsumoId("i1");
        segundo.setCantidad(4);
        segundo.setCostoUnitario(5);
        cosecha.setInsumosUsados(List.of(primero, segundo));

        var reporte = servicio.reporteCostosPorCosecha(null, null, null);

        assertEquals(1, reporte.size());
        assertEquals(26.0, reporte.get(0).costoInsumos());
    }

    @Test
    void asignarEmpleadosNoDuplicaElEquipo() {
        cosecha.getEmpleadosIds().add("e1");
        when(repo.findById("c1")).thenReturn(Optional.of(cosecha));
        when(clientes.empleado("e1")).thenReturn(Map.of("estado", "ACTIVO", "nombres", "Ana", "apellidos", "Ruiz"));
        when(clientes.empleado("e2")).thenReturn(Map.of("estado", "ACTIVO", "nombres", "Luis", "apellidos", "Díaz"));
        when(repo.save(cosecha)).thenReturn(cosecha);

        Cosecha actualizada = servicio.asignarEmpleados("c1", new AsignacionRequest(List.of("e1", "e2", "e2")));

        assertEquals(List.of("e1", "e2"), actualizada.getEmpleadosIds());
    }

    @Test
    void misLaboresConsultaSoloLasCosechasDelEmpleado() {
        when(repo.buscarPorEmpleado("e1")).thenReturn(List.of(cosecha));

        assertEquals(List.of(cosecha), servicio.misLabores("e1"));
        verify(repo).buscarPorEmpleado("e1");
    }
}
