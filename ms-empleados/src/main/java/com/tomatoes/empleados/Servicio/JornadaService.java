package com.tomatoes.empleados.Servicio;

import com.tomatoes.empleados.Dto.JornadaRequest;
import com.tomatoes.empleados.Dto.RevisionJornadaRequest;
import com.tomatoes.empleados.Dto.ResumenCostoLaboral;
import com.tomatoes.empleados.Dto.ResumenCostoLaboralPorCosecha;
import com.tomatoes.empleados.Dto.ResumenHoras;
import com.tomatoes.empleados.Entidades.Empleado;
import com.tomatoes.empleados.Entidades.EstadoJornada;
import com.tomatoes.empleados.Entidades.Jornada;
import com.tomatoes.empleados.Excepciones.NegocioException;
import com.tomatoes.empleados.Excepciones.NoEncontradoException;
import com.tomatoes.empleados.Repositorio.EmpleadoRepository;
import com.tomatoes.empleados.Repositorio.JornadaRepository;
import com.tomatoes.empleados.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JornadaService {

    private static final LocalDate MINIMA = LocalDate.of(2000, 1, 1);
    private static final LocalDate MAXIMA = LocalDate.of(2100, 12, 31);

    private final JornadaRepository repo;
    private final EmpleadoRepository empleados;

    public JornadaService(JornadaRepository repo, EmpleadoRepository empleados) {
        this.repo = repo;
        this.empleados = empleados;
    }

    public Jornada registrar(String empleadoId, JornadaRequest r) {
        Jornada j = new Jornada();
        j.setEmpleadoId(empleadoId);
        j.setFecha(r.fecha());
        j.setHoras(r.horas());
        j.setLabor(r.labor().trim());
        j.setCosechaId(r.cosechaId() == null || r.cosechaId().isBlank() ? null : r.cosechaId());
        j.setObservaciones(r.observaciones());
        j.setEstadoRevision(EstadoJornada.PENDIENTE);
        return repo.save(j);
    }

    public Jornada revisar(String jornadaId, RevisionJornadaRequest request, UsuarioAutenticado revisor) {
        if (request.estado() != EstadoJornada.APROBADA && request.estado() != EstadoJornada.RECHAZADA) {
            throw new NegocioException("La revisión debe aprobar o rechazar la jornada.");
        }
        Jornada jornada = repo.findById(jornadaId)
                .orElseThrow(() -> new NoEncontradoException("No existe la jornada con id " + jornadaId));
        if (jornada.getEstadoRevision() != null && jornada.getEstadoRevision() != EstadoJornada.PENDIENTE) {
            throw new NegocioException("La jornada ya fue revisada.");
        }
        jornada.setEstadoRevision(request.estado());
        jornada.setRevisorId(revisor.id());
        jornada.setRevisorNombre(revisor.nombre());
        jornada.setFechaRevision(LocalDateTime.now());
        jornada.setObservacionRevision(request.observacion());
        return repo.save(jornada);
    }

    public List<Jornada> deEmpleado(String empleadoId) {
        return repo.findByEmpleadoIdOrderByFechaDesc(empleadoId);
    }

    public List<Jornada> listar(String empleadoId, LocalDate desde, LocalDate hasta) {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "fecha")).stream()
                .filter(j -> j.getFecha() != null)
                .filter(j -> empleadoId == null || empleadoId.isBlank() || empleadoId.equals(j.getEmpleadoId()))
                .filter(j -> desde == null || !j.getFecha().isBefore(desde))
                .filter(j -> hasta == null || !j.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    /** Total de horas laboradas por empleado en el periodo (RF-18). */
    public List<ResumenHoras> reporteHoras(LocalDate desde, LocalDate hasta) {
        List<Jornada> jornadas = listar(null, desde, hasta);
        Map<String, List<Jornada>> porEmpleado = jornadas.stream().collect(Collectors.groupingBy(Jornada::getEmpleadoId));
        Map<String, String> nombres = new HashMap<>();
        for (Empleado e : empleados.findAllById(porEmpleado.keySet())) {
            nombres.put(e.getId(), e.getNombres() + " " + e.getApellidos());
        }
        return porEmpleado.entrySet().stream()
                .map(en -> new ResumenHoras(en.getKey(), nombres.getOrDefault(en.getKey(), "Empleado eliminado"),
                        en.getValue().stream().mapToDouble(Jornada::getHoras).sum(), en.getValue().size()))
                .sorted(Comparator.comparingDouble(ResumenHoras::totalHoras).reversed())
                .collect(Collectors.toList());
    }

    public List<ResumenCostoLaboral> reporteCostos(LocalDate desde, LocalDate hasta) {
        Map<String, List<Jornada>> porEmpleado = listar(null, desde, hasta).stream()
                .filter(j -> j.getEstadoRevision() == EstadoJornada.APROBADA)
                .collect(Collectors.groupingBy(Jornada::getEmpleadoId));
        Map<String, Empleado> catalogo = empleados.findAllById(porEmpleado.keySet()).stream()
                .collect(Collectors.toMap(Empleado::getId, e -> e));
        return porEmpleado.entrySet().stream().map(entry -> {
            Empleado empleado = catalogo.get(entry.getKey());
            if (empleado == null || empleado.getTarifaHora() == null) {
                throw new NegocioException("El empleado " + entry.getKey()
                        + " no tiene una tarifa por hora configurada.");
            }
            BigDecimal horas = entry.getValue().stream()
                    .map(j -> BigDecimal.valueOf(j.getHoras()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal costo = horas.multiply(empleado.getTarifaHora()).setScale(2, RoundingMode.HALF_UP);
            return new ResumenCostoLaboral(empleado.getId(),
                    empleado.getNombres() + " " + empleado.getApellidos(),
                    horas.doubleValue(), entry.getValue().size(), empleado.getTarifaHora(), costo);
        }).sorted(Comparator.comparing(ResumenCostoLaboral::costoTotal).reversed()).collect(Collectors.toList());
    }

    public List<ResumenCostoLaboralPorCosecha> reporteCostosPorCosecha(LocalDate desde, LocalDate hasta) {
        Map<String, List<Jornada>> porCosecha = new LinkedHashMap<>();
        listar(null, desde, hasta).stream()
        .filter(j -> j.getEstadoRevision() == EstadoJornada.APROBADA)
        .forEach(j -> porCosecha.computeIfAbsent(j.getCosechaId(), key -> new ArrayList<>()).add(j));

        Set<String> empleadoIds = porCosecha.values().stream().flatMap(List::stream)
        .map(Jornada::getEmpleadoId).collect(Collectors.toSet());
        Map<String, Empleado> catalogo = empleados.findAllById(empleadoIds).stream()
        .collect(Collectors.toMap(Empleado::getId, e -> e));
        return porCosecha.entrySet().stream().map(entry -> {
            BigDecimal horas = BigDecimal.ZERO;
            BigDecimal costo = BigDecimal.ZERO;
            for (Jornada jornada : entry.getValue()) {
        Empleado empleado = catalogo.get(jornada.getEmpleadoId());
        if (empleado == null || empleado.getTarifaHora() == null) {
            throw new NegocioException("El empleado " + jornada.getEmpleadoId()
                    + " no tiene una tarifa por hora configurada.");
        }
        BigDecimal horasJornada = BigDecimal.valueOf(jornada.getHoras());
        horas = horas.add(horasJornada);
        costo = costo.add(horasJornada.multiply(empleado.getTarifaHora()));
            }
            return new ResumenCostoLaboralPorCosecha(entry.getKey(), horas.doubleValue(), entry.getValue().size(),
            costo.setScale(2, RoundingMode.HALF_UP));
        }).sorted(Comparator.comparing(row -> row.cosechaId() == null ? "" : row.cosechaId()))
        .collect(Collectors.toList());
    }
}
