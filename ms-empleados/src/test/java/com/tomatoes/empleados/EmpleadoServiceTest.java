package com.tomatoes.empleados;

import com.tomatoes.empleados.Dto.EmpleadoRequest;
import com.tomatoes.empleados.Entidades.Empleado;
import com.tomatoes.empleados.Entidades.Estado;
import com.tomatoes.empleados.Entidades.Rol;
import com.tomatoes.empleados.Excepciones.NegocioException;
import com.tomatoes.empleados.Repositorio.EmpleadoRepository;
import com.tomatoes.empleados.Servicio.EmpleadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {

    @Mock EmpleadoRepository repo;
    @Mock PasswordEncoder encoder;
    @InjectMocks EmpleadoService servicio;

    private EmpleadoRequest solicitud(String correo, String documento) {
        return new EmpleadoRequest("Luis", "Pérez", documento, correo, "Clave1234", "Operario de campo", Rol.OPERARIO, LocalDate.now());
    }

    @Test
    void crearRechazaCorreoDuplicado() {
        when(repo.findByCorreo("luis@tomatoes.com")).thenReturn(Optional.of(new Empleado()));
        assertThrows(NegocioException.class, () -> servicio.crear(solicitud("luis@tomatoes.com", "12345678")));
        verify(repo, never()).save(any());
    }

    @Test
    void crearGuardaContrasenaCifradaYEstadoActivo() {
        when(encoder.encode("Clave1234")).thenReturn("HASH");
        when(repo.save(any(Empleado.class))).thenAnswer(inv -> inv.getArgument(0));
        Empleado e = servicio.crear(solicitud("LUIS@Tomatoes.com", "12345678"));
        assertEquals("HASH", e.getPasswordHash());
        assertEquals(Estado.ACTIVO, e.getEstado());
        assertEquals("luis@tomatoes.com", e.getCorreo());
    }

    @Test
    void noPermiteDesactivarSuPropioUsuario() {
        assertThrows(NegocioException.class, () -> servicio.desactivar("abc", "abc"));
    }

    @Test
    void contadorPuedeDefinirTarifaHoraCero() {
        Empleado empleado = new Empleado();
        empleado.setId("e1");
        empleado.setNombres("Luis");
        empleado.setApellidos("Pérez");
        empleado.setCargo("Operario");
        when(repo.findById("e1")).thenReturn(Optional.of(empleado));
        when(repo.save(empleado)).thenAnswer(inv -> inv.getArgument(0));

        var tarifa = servicio.definirTarifaHora("e1", BigDecimal.ZERO);

        assertEquals(BigDecimal.ZERO, tarifa.tarifaHora());
        assertEquals("Luis Pérez", tarifa.nombre());
    }

    @Test
    void noPermiteTarifaHoraNegativa() {
        assertThrows(NegocioException.class,
                () -> servicio.definirTarifaHora("e1", new BigDecimal("-0.01")));
        verify(repo, never()).save(any());
    }

    @Test
    void editarEmpleadoConservaLaTarifaHoraDefinida() {
        Empleado empleado = new Empleado();
        empleado.setId("e1");
        empleado.setTarifaHora(new BigDecimal("12500.00"));
        when(repo.findById("e1")).thenReturn(Optional.of(empleado));
        when(repo.findByDocumento("12345678")).thenReturn(Optional.empty());
        when(repo.findByCorreo("luis@tomatoes.com")).thenReturn(Optional.empty());
        when(repo.save(empleado)).thenReturn(empleado);
        EmpleadoRequest cambios = new EmpleadoRequest(
                "Luis", "Pérez", "12345678", "luis@tomatoes.com", null,
                "Operario de campo", Rol.OPERARIO, LocalDate.now());

        Empleado actualizado = servicio.actualizar("e1", cambios);

        assertEquals(new BigDecimal("12500.00"), actualizado.getTarifaHora());
    }
}
