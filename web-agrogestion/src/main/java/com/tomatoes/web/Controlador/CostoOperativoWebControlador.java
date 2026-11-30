package com.tomatoes.web.Controlador;

import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import com.tomatoes.web.Util.Datos;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CostoOperativoWebControlador {

    private final ClienteApi api;

    public CostoOperativoWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/reportes/costos-operativos")
    @PreAuthorize("hasAnyRole('CONTADOR','GERENTE','ADMINISTRADOR')")
    public String reporte(@RequestParam(required = false) String desde,
                          @RequestParam(required = false) String hasta,
                          @RequestParam(required = false) String loteId,
                          Model model) {
        String desdeEfectivo = desde == null ? Datos.hace(30) : desde;
        Map<String, String> filtros = Datos.filtro("desde", desdeEfectivo, "hasta", hasta);
        Map<String, String> filtrosLote = Datos.filtro("desde", desdeEfectivo, "hasta", hasta, "loteId", loteId);

        List<Map<String, Object>> referenciasCosecha = api.lista(Ms.COSECHAS, "/api/reportes/costos-cosecha");
        List<Map<String, Object>> costosInsumos = api.lista(Ms.COSECHAS, "/api/reportes/costos-cosecha", filtrosLote);
        List<Map<String, Object>> costosLaborales = api.lista(Ms.EMPLEADOS,
                "/api/jornadas/reporte-costos-cosecha", filtros);

        Map<String, String> lotePorCosecha = new LinkedHashMap<>();
        Map<String, String> nombrePorLote = new LinkedHashMap<>();
        for (Map<String, Object> cosecha : referenciasCosecha) {
            String cosechaId = texto(cosecha.get("cosechaId"));
            String id = texto(cosecha.get("loteId"));
            if (!cosechaId.isBlank() && !id.isBlank()) lotePorCosecha.put(cosechaId, id);
            if (!id.isBlank()) nombrePorLote.put(id, texto(cosecha.get("lote")));
        }

        Map<String, Map<String, Object>> porLote = new LinkedHashMap<>();
        for (Map<String, Object> costo : costosInsumos) {
            String id = texto(costo.get("loteId"));
            Map<String, Object> fila = filaLote(porLote, id, texto(costo.get("lote")));
            fila.put("costoInsumos", decimal(fila.get("costoInsumos")).add(decimal(costo.get("costoInsumos"))));
        }

        BigDecimal costoSinCosecha = BigDecimal.ZERO;
        BigDecimal horasSinCosecha = BigDecimal.ZERO;
        int jornadasSinCosecha = 0;
        for (Map<String, Object> costo : costosLaborales) {
            String cosechaId = texto(costo.get("cosechaId"));
            String id = lotePorCosecha.get(cosechaId);
            if (cosechaId.isBlank() || id == null) {
                costoSinCosecha = costoSinCosecha.add(decimal(costo.get("costoTotal")));
                horasSinCosecha = horasSinCosecha.add(decimal(costo.get("totalHoras")));
                jornadasSinCosecha += (int) Datos.numero(costo.get("jornadas"));
                continue;
            }
            if (loteId != null && !loteId.isBlank() && !loteId.equals(id)) continue;
            Map<String, Object> fila = filaLote(porLote, id, nombrePorLote.getOrDefault(id, "Lote"));
            fila.put("costoManoObra", decimal(fila.get("costoManoObra")).add(decimal(costo.get("costoTotal"))));
        }

        List<Map<String, Object>> filas = new ArrayList<>(porLote.values());
        for (Map<String, Object> fila : filas) {
            fila.put("costoTotal", decimal(fila.get("costoInsumos")).add(decimal(fila.get("costoManoObra"))));
        }
        filas.sort(Comparator.comparing(row -> decimal(row.get("costoTotal")), Comparator.reverseOrder()));
        BigDecimal costoTotal = filas.stream().map(row -> decimal(row.get("costoTotal")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("filas", filas);
        model.addAttribute("desde", desdeEfectivo);
        model.addAttribute("hasta", hasta == null ? "" : hasta);
        model.addAttribute("loteSel", loteId == null ? "" : loteId);
        model.addAttribute("lotes", nombrePorLote.entrySet().stream()
                .map(entry -> Map.of("id", entry.getKey(), "nombre", entry.getValue())).toList());
        model.addAttribute("costoTotal", costoTotal);
        model.addAttribute("costoSinCosecha", costoSinCosecha);
        model.addAttribute("horasSinCosecha", horasSinCosecha);
        model.addAttribute("jornadasSinCosecha", jornadasSinCosecha);
        return "reporte/costos-operativos";
    }

    private Map<String, Object> filaLote(Map<String, Map<String, Object>> porLote, String id, String nombre) {
        return porLote.computeIfAbsent(id, key -> {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("loteId", id);
            fila.put("lote", nombre);
            fila.put("costoInsumos", BigDecimal.ZERO);
            fila.put("costoManoObra", BigDecimal.ZERO);
            fila.put("costoTotal", BigDecimal.ZERO);
            return fila;
        });
    }

    private String texto(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private BigDecimal decimal(Object value) {
        if (value instanceof BigDecimal decimal) return decimal;
        if (value instanceof Number number) return new BigDecimal(number.toString());
        if (value == null || value.toString().isBlank()) return BigDecimal.ZERO;
        return new BigDecimal(value.toString());
    }
}
