package com.tomatoes.cosechas;

import com.tomatoes.cosechas.Dto.VisitaTecnicaRequest;
import com.tomatoes.cosechas.Entidades.Cosecha;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Repositorio.CosechaRepository;
import com.tomatoes.cosechas.Repositorio.LoteRepository;
import com.tomatoes.cosechas.Repositorio.VisitaTecnicaRepository;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import com.tomatoes.cosechas.Servicio.VisitaTecnicaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitaTecnicaServiceTest {

    @Mock VisitaTecnicaRepository visitas;
    @Mock LoteRepository lotes;
    @Mock CosechaRepository cosechas;
    @InjectMocks VisitaTecnicaService servicio;

    private final UsuarioAutenticado tecnico =
            new UsuarioAutenticado("t1", "tecnico@tomatoes.com", "Técnico", "TECNICO_AGRONOMO", "token");

    @Test
    void registraVisitaRealizadaConLoteYCosechaRelacionados() {
        Lote lote = new Lote();
        lote.setId("l1");
        lote.setNombre("Norte");
        Cosecha cosecha = new Cosecha();
        cosecha.setId("c1");
        cosecha.setLoteId("l1");
        when(lotes.findById("l1")).thenReturn(Optional.of(lote));
        when(cosechas.findById("c1")).thenReturn(Optional.of(cosecha));
        when(visitas.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var visita = servicio.registrar(new VisitaTecnicaRequest(
                "l1", "c1", LocalDate.of(2026, 11, 25), "Plaga detectada", "Aplicar control biológico"), tecnico);

        assertEquals("Norte", visita.getLoteNombre());
        assertEquals("c1", visita.getCosechaId());
        assertEquals("t1", visita.getTecnicoId());
    }

    @Test
    void rechazaCosechaQueNoPerteneceAlLoteDeLaVisita() {
        Lote lote = new Lote();
        lote.setId("l1");
        Cosecha cosecha = new Cosecha();
        cosecha.setId("c2");
        cosecha.setLoteId("l2");
        when(lotes.findById("l1")).thenReturn(Optional.of(lote));
        when(cosechas.findById("c2")).thenReturn(Optional.of(cosecha));

        assertThrows(NegocioException.class, () -> servicio.registrar(new VisitaTecnicaRequest(
                "l1", "c2", LocalDate.now(), "Hallazgo", "Recomendación"), tecnico));
        verify(visitas, never()).save(any());
    }
}
