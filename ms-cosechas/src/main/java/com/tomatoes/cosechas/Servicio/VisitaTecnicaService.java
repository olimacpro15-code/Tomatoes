package com.tomatoes.cosechas.Servicio;

import com.tomatoes.cosechas.Dto.VisitaTecnicaRequest;
import com.tomatoes.cosechas.Entidades.Cosecha;
import com.tomatoes.cosechas.Entidades.Lote;
import com.tomatoes.cosechas.Entidades.VisitaTecnica;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Excepciones.NoEncontradoException;
import com.tomatoes.cosechas.Repositorio.CosechaRepository;
import com.tomatoes.cosechas.Repositorio.LoteRepository;
import com.tomatoes.cosechas.Repositorio.VisitaTecnicaRepository;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VisitaTecnicaService {

    private final VisitaTecnicaRepository visitas;
    private final LoteRepository lotes;
    private final CosechaRepository cosechas;

    public VisitaTecnicaService(VisitaTecnicaRepository visitas, LoteRepository lotes, CosechaRepository cosechas) {
        this.visitas = visitas;
        this.lotes = lotes;
        this.cosechas = cosechas;
    }

    public List<VisitaTecnica> listar(String loteId, LocalDate desde, LocalDate hasta) {
        return visitas.findAll(Sort.by(Sort.Direction.DESC, "fecha")).stream()
                .filter(visita -> loteId == null || loteId.isBlank() || loteId.equals(visita.getLoteId()))
                .filter(visita -> desde == null || !visita.getFecha().isBefore(desde))
                .filter(visita -> hasta == null || !visita.getFecha().isAfter(hasta))
                .toList();
    }

    public VisitaTecnica registrar(VisitaTecnicaRequest request, UsuarioAutenticado tecnico) {
        Lote lote = lotes.findById(request.loteId())
                .orElseThrow(() -> new NoEncontradoException("No existe el lote seleccionado."));
        String cosechaId = request.cosechaId() == null || request.cosechaId().isBlank()
                ? null : request.cosechaId().trim();
        if (cosechaId != null) {
            Cosecha cosecha = cosechas.findById(cosechaId)
                    .orElseThrow(() -> new NoEncontradoException("No existe la cosecha seleccionada."));
            if (!lote.getId().equals(cosecha.getLoteId())) {
                throw new NegocioException("La cosecha seleccionada no pertenece al lote indicado.");
            }
        }

        VisitaTecnica visita = new VisitaTecnica();
        visita.setLoteId(lote.getId());
        visita.setLoteNombre(lote.getNombre());
        visita.setCosechaId(cosechaId);
        visita.setFecha(request.fecha());
        visita.setHallazgos(request.hallazgos().trim());
        visita.setRecomendaciones(request.recomendaciones().trim());
        visita.setTecnicoId(tecnico.id());
        visita.setTecnicoNombre(tecnico.nombre());
        visita.setFechaRegistro(LocalDateTime.now());
        return visitas.save(visita);
    }
}
