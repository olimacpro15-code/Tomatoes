package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.ProveedorRequest;
import com.tomatoes.insumos.Entidades.Proveedor;
import com.tomatoes.insumos.Excepciones.NegocioException;
import com.tomatoes.insumos.Repositorio.InsumoRepository;
import com.tomatoes.insumos.Repositorio.ProveedorRepository;
import com.tomatoes.insumos.Servicio.ProveedorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock ProveedorRepository proveedores;
    @Mock InsumoRepository insumos;
    @InjectMocks ProveedorService servicio;

    @Test
    void rechazaNitDuplicadoAlCrearProveedor() {
        when(proveedores.findByNit("900123")).thenReturn(Optional.of(new Proveedor()));

        assertThrows(NegocioException.class,
                () -> servicio.crear(new ProveedorRequest("Agro", " 900123 ", null, null)));

        verify(proveedores, never()).save(any());
    }

    @Test
    void editarProveedorConservaNitPropio() {
        Proveedor existente = new Proveedor();
        existente.setId("p1");
        existente.setNit("900123");
        when(proveedores.findById("p1")).thenReturn(Optional.of(existente));
        when(proveedores.findByNit("900123")).thenReturn(Optional.of(existente));
        when(proveedores.save(existente)).thenReturn(existente);

        servicio.actualizar("p1", new ProveedorRequest("Agro actualizado", "900123", null, null));

        verify(proveedores).save(existente);
    }
}
