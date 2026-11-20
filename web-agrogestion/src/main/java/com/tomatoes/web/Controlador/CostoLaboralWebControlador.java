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
import java.util.List;
import java.util.Map;

@Controller
public class CostoLaboralWebControlador {

    private final ClienteApi api;

    public CostoLaboralWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/reportes/costos-mano-obra")
    @PreAuthorize("hasRole('CONTADOR')")
    public String reporte(@RequestParam(required = false) String desde,
                          @RequestParam(required = false) String hasta, Model model) {
        String desdeEfectivo = desde == null ? Datos.hace(30) : desde;
        List<Map<String, Object>> filas = api.lista(Ms.EMPLEADOS, "/api/jornadas/reporte-costos",
                Datos.filtro("desde", desdeEfectivo, "hasta", hasta));
        BigDecimal costoTotal = filas.stream()
                .map(f -> {
                    if (!(f.get("costoTotal") instanceof Number n)) {
                        throw new IllegalStateException("El reporte de costos no contiene un costo numérico por empleado.");
                    }
                    return new BigDecimal(n.toString());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("filas", filas);
        model.addAttribute("costoTotal", costoTotal);
        model.addAttribute("horasTotal", Datos.suma(filas, "totalHoras"));
        model.addAttribute("desde", desdeEfectivo);
        model.addAttribute("hasta", hasta == null ? "" : hasta);
        return "reporte/costos-mano-obra";
    }
}
