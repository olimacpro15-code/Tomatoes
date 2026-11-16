package com.tomatoes.cosechas;

import com.tomatoes.cosechas.Dto.LoteRequest;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Repositorio.CosechaRepository;
import com.tomatoes.cosechas.Repositorio.LoteRepository;
import com.tomatoes.cosechas.Servicio.LoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoteServiceTest {

    @Mock LoteRepository lotes;
    @Mock CosechaRepository cosechas;
    @InjectMocks LoteService servicio;

    @Test
    void rechazaNombreDeLoteDuplicadoSinDistinguirMayusculas() {
        when(lotes.findByNombreIgnoreCase("Lote Norte")).thenReturn(Optional.of(new Lote()));

        assertThrows(NegocioException.class,
                () -> servicio.crear(new LoteRequest(" Lote Norte ", 2.0, "Vereda 1", "Tomate")));

        verify(lotes, never()).save(any());
    }
}
