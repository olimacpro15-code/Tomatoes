package com.tomatoes.insumos;

import com.tomatoes.insumos.Dto.InsumoRequest;
import com.tomatoes.insumos.Entidades.Categoria;
import com.tomatoes.insumos.Entidades.Estado;
import com.tomatoes.insumos.Entidades.Insumo;
import com.tomatoes.insumos.Repositorio.InsumoRepository;
import com.tomatoes.insumos.Repositorio.MovimientoRepository;
import com.tomatoes.insumos.Repositorio.ProveedorRepository;
import com.tomatoes.insumos.Servicio.InsumoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsumoServiceTest {

    @Mock InsumoRepository insumos;
    @Mock ProveedorRepository proveedores;
    @Mock MovimientoRepository movimientos;
    @InjectMocks InsumoService servicio;

    @Test
    void alertaIncluyeStockIgualAlMinimoYExcluyeInactivos() {
        Insumo igualAlMinimo = insumo("i1", 5, 5, Estado.ACTIVO);
        Insumo bajoMinimo = insumo("i2", 2, 5, Estado.ACTIVO);
        when(insumos.findByEstado(Estado.ACTIVO)).thenReturn(List.of(igualAlMinimo, bajoMinimo));

        List<Insumo> alerta = servicio.stockBajo();

        assertEquals(List.of("i2", "i1"), alerta.stream().map(Insumo::getId).toList());
        verify(insumos).findByEstado(Estado.ACTIVO);
    }

    @Test
    void editarInsumoNoAlteraElStockActual() {
        Insumo existente = insumo("i1", 20, 5, Estado.ACTIVO);
        when(insumos.findById("i1")).thenReturn(Optional.of(existente));
        when(insumos.save(existente)).thenReturn(existente);

        Insumo actualizado = servicio.actualizar("i1",
                new InsumoRequest("Urea granulada", Categoria.FERTILIZANTE, "kg", null, 8.0, 1200.0, null));

        assertEquals(20, actualizado.getStockActual());
        assertEquals("Urea granulada", actualizado.getNombre());
    }

    private Insumo insumo(String id, double stock, double minimo, Estado estado) {
        Insumo insumo = new Insumo();
        insumo.setId(id);
        insumo.setStockActual(stock);
        insumo.setStockMinimo(minimo);
        insumo.setEstado(estado);
        return insumo;
    }
}
