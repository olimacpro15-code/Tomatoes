package com.tomatoes.cosechas.Servicio;

import com.tomatoes.cosechas.Dto.*;
import com.tomatoes.cosechas.Entidades.*;
import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Excepciones.NoEncontradoException;
import com.tomatoes.cosechas.Repositorio.CosechaRepository;
import com.tomatoes.cosechas.Repositorio.LoteRepository;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CosechaService {

    private final CosechaRepository repo;
    private final LoteRepository lotes;
    private final ClienteMicroservicios clientes;

    public CosechaService(CosechaRepository repo, LoteRepository lotes, ClienteMicroservicios clientes) {
        this.repo = repo;
        this.lotes = lotes;
        this.clientes = clientes;
    }

    public List<Cosecha> listar(EstadoCosecha estado, String loteId) {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "fechaInicio")).stream()
                .filter(c -> estado == null || c.getEstado() == estado)
                .filter(c -> loteId == null || loteId.isBlank() || loteId.equals(c.getLoteId()))
                .collect(Collectors.toList());
    }

    public Cosecha obtener(String id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("No existe la cosecha con id " + id));
    }

    /** HU-04: labores (cosechas) en las que el operario está asignado. */
    public List<Cosecha> misLabores(String empleadoId) {
        return repo.buscarPorEmpleado(empleadoId);
    }

    public Cosecha crear(CosechaRequest r) {
        Lote lote = lotes.findById(r.loteId()).orElseThrow(() -> new NegocioException("El lote seleccionado no existe."));
        if (lote.getEstado() != Estado.ACTIVO) {
            throw new NegocioException("El lote " + lote.getNombre() + " está desactivado.");
        }
        validarFechas(r.fechaInicio(), r.fechaFin());
        Cosecha c = new Cosecha();
        c.setLoteId(lote.getId());
        c.setFechaInicio(r.fechaInicio());
        c.setFechaFin(r.fechaFin());
        c.setEstado(EstadoCosecha.PLANEADA);
        return repo.save(c);
    }

    /** RF-10 y RF-11: cambia el estado y registra producción; la calidad se gestiona por inspección. */
    public Cosecha cambiarEstado(String id, EstadoCosechaRequest r) {
        Cosecha c = obtener(id);
        if (r.calidad() != null) {
            throw new NegocioException("La clasificación de calidad debe registrarla el Inspector de Calidad.");
        }
        if (c.getEstado() == EstadoCosecha.FINALIZADA) {
            throw new NegocioException("La cosecha ya está finalizada y no admite cambios.");
        }
        if (r.estado().ordinal() < c.getEstado().ordinal()) {
            throw new NegocioException("No se puede retroceder el estado de la cosecha.");
        }
        if (r.cantidadKg() != null) c.setCantidadKg(r.cantidadKg());
        if (r.estado() == EstadoCosecha.FINALIZADA) {
            if (c.getCantidadKg() == null || c.getCantidadKg() <= 0) {
                throw new NegocioException("Para finalizar la cosecha registre la cantidad cosechada (kg).");
            }
            if (c.getEstadoInspeccion() != EstadoInspeccion.APROBADA || c.getCalidad() == null) {
                throw new NegocioException("Para finalizar la cosecha requiere una inspección de calidad aprobada.");
            }
            c.setFechaFin(r.fechaFin() != null ? r.fechaFin() : (c.getFechaFin() != null ? c.getFechaFin() : LocalDate.now()));
        } else if (r.fechaFin() != null) {
            c.setFechaFin(r.fechaFin());
        }
        validarFechas(c.getFechaInicio(), c.getFechaFin());
        c.setEstado(r.estado());
        return repo.save(c);
    }

    public Cosecha inspeccionar(String id, InspeccionCalidadRequest request, UsuarioAutenticado inspector) {
        Cosecha c = modificable(id);
        if (request.estado() != EstadoInspeccion.APROBADA && request.estado() != EstadoInspeccion.RECHAZADA) {
            throw new NegocioException("La inspección debe aprobarse o rechazarse.");
        }
        if (request.calidad() == null) {
            throw new NegocioException("Debe indicar la clasificación de calidad.");
        }
        if (c.getEstadoInspeccion() == EstadoInspeccion.APROBADA) {
            throw new NegocioException("La calidad ya fue aprobada y no puede modificarse.");
        }
        c.setCalidad(request.calidad());
        c.setEstadoInspeccion(request.estado());
        c.setInspectorId(inspector.id());
        c.setInspectorNombre(inspector.nombre());
        c.setFechaInspeccion(LocalDate.now());
        c.setObservacionCalidad(request.observacion());
        return repo.save(c);
    }

    /** RF-12: solo se asignan empleados activos (se valida contra ms-empleados). */
    public Cosecha asignarEmpleados(String id, AsignacionRequest r) {
        Cosecha c = modificable(id);
        for (String empleadoId : r.empleadosIds()) {
            Map<String, Object> e = clientes.empleado(empleadoId);
            if (!"ACTIVO".equals(e.get("estado"))) {
                throw new NegocioException("El empleado " + e.get("nombres") + " " + e.get("apellidos") + " no está activo.");
            }
            if (!c.getEmpleadosIds().contains(empleadoId)) c.getEmpleadosIds().add(empleadoId);
        }
        return repo.save(c);
    }

    public Cosecha quitarEmpleado(String id, String empleadoId) {
        Cosecha c = modificable(id);
        c.getEmpleadosIds().remove(empleadoId);
        return repo.save(c);
    }

    /** RF-15: descuenta el insumo del inventario (llamada REST a ms-insumos) y lo registra en la cosecha. */
    public Cosecha registrarInsumo(String id, ConsumoRequest r) {
        Cosecha c = modificable(id);
        Map<String, Object> insumo = clientes.insumo(r.insumoId());
        if (insumo == null || !(insumo.get("costoUnitario") instanceof Number costoUnitario)
                || costoUnitario.doubleValue() < 0 || insumo.get("nombre") == null) {
            throw new NegocioException("El servicio de insumos no devolvió un costo y nombre válidos.");
        }
        clientes.consumirInsumo(r.insumoId(), r.cantidad(), id); // lanza error si no hay stock suficiente
        InsumoUsado u = new InsumoUsado();
        u.setInsumoId(r.insumoId());
        u.setInsumoNombre(String.valueOf(insumo.get("nombre")));
        u.setCantidad(r.cantidad());
        u.setCostoUnitario(costoUnitario.doubleValue());
        c.getInsumosUsados().add(u);
        return repo.save(c);
    }

    public List<ReporteCostoCosecha> reporteCostosPorCosecha(LocalDate desde, LocalDate hasta, String loteId) {
        Map<String, Lote> catalogo = lotes.findAll().stream().collect(Collectors.toMap(Lote::getId, l -> l));
        return repo.findAll().stream()
                .filter(c -> loteId == null || loteId.isBlank() || loteId.equals(c.getLoteId()))
                .filter(c -> {
                    LocalDate fecha = c.getFechaFin() != null ? c.getFechaFin() : c.getFechaInicio();
                    return fecha != null && (desde == null || !fecha.isBefore(desde))
                            && (hasta == null || !fecha.isAfter(hasta));
                })
                .map(c -> {
                    Lote lote = catalogo.get(c.getLoteId());
                    double costo = c.getInsumosUsados().stream()
                            .mapToDouble(u -> u.getCantidad() * u.getCostoUnitario()).sum();
                    return new ReporteCostoCosecha(c.getId(), c.getLoteId(),
                            lote != null ? lote.getNombre() : "Lote eliminado",
                            c.getFechaInicio(), c.getFechaFin(), c.getCantidadKg(), costo);
                })
                .sorted(Comparator.comparing(ReporteCostoCosecha::fechaInicio,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    /** RF-17: producción total por lote; usa la fecha de fin (o la de inicio si aún no termina) para el rango. */
    public List<ReporteProduccion> reporteProduccion(LocalDate desde, LocalDate hasta, String loteId) {
        Map<String, Lote> catalogo = lotes.findAll().stream().collect(Collectors.toMap(Lote::getId, l -> l));
        Map<String, List<Cosecha>> porLote = repo.findAll().stream()
                .filter(c -> c.getCantidadKg() != null && c.getCantidadKg() > 0)
                .filter(c -> loteId == null || loteId.isBlank() || loteId.equals(c.getLoteId()))
                .filter(c -> {
                    LocalDate f = c.getFechaFin() != null ? c.getFechaFin() : c.getFechaInicio();
                    return (desde == null || !f.isBefore(desde)) && (hasta == null || !f.isAfter(hasta));
                })
                .collect(Collectors.groupingBy(Cosecha::getLoteId));
        return porLote.entrySet().stream().map(en -> {
            Lote l = catalogo.get(en.getKey());
            double kg = en.getValue().stream().mapToDouble(Cosecha::getCantidadKg).sum();
            double costo = en.getValue().stream().flatMap(c -> c.getInsumosUsados().stream())
                    .mapToDouble(u -> u.getCantidad() * u.getCostoUnitario()).sum();
            return new ReporteProduccion(en.getKey(), l != null ? l.getNombre() : "Lote eliminado",
                    l != null ? l.getCultivo() : "-", en.getValue().size(), kg, costo);
        }).sorted(Comparator.comparingDouble(ReporteProduccion::totalKg).reversed()).collect(Collectors.toList());
    }

    private Cosecha modificable(String id) {
        Cosecha c = obtener(id);
        if (c.getEstado() == EstadoCosecha.FINALIZADA) {
            throw new NegocioException("La cosecha está finalizada y no admite cambios.");
        }
        return c;
    }

    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new NegocioException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
    }
}
