package com.tomatoes.web.Controlador;

import com.tomatoes.web.Excepciones.ApiException;
import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import com.tomatoes.web.Util.Datos;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class DesactivacionWebControlador {

    private final ClienteApi api;

    public DesactivacionWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/desactivaciones")
    public String listar(Model model) {
        List<Map<String, Object>> solicitudes = new ArrayList<>();
        solicitudes.addAll(api.lista(Ms.EMPLEADOS, "/api/desactivaciones", Datos.filtro("estado", "PENDIENTE")));
        solicitudes.addAll(api.lista(Ms.INSUMOS, "/api/desactivaciones", Datos.filtro("estado", "PENDIENTE")));
        solicitudes.addAll(api.lista(Ms.COSECHAS, "/api/desactivaciones", Datos.filtro("estado", "PENDIENTE")));
        solicitudes.sort(Comparator.comparing(s -> String.valueOf(s.get("fechaSolicitud")), Comparator.reverseOrder()));
        model.addAttribute("solicitudes", solicitudes);
        return "desactivacion/lista";
    }

    @PostMapping("/desactivaciones/{tipo}/{id}/decision")
    public String decidir(@PathVariable String tipo, @PathVariable String id,
                          @RequestParam Map<String, String> parametros, RedirectAttributes ra) {
        Ms servicio = switch (tipo) {
            case "EMPLEADO" -> Ms.EMPLEADOS;
            case "INSUMO", "PROVEEDOR" -> Ms.INSUMOS;
            case "LOTE" -> Ms.COSECHAS;
            default -> null;
        };
        if (servicio == null) {
            ra.addFlashAttribute("error", "El tipo de solicitud no es válido.");
            return "redirect:/desactivaciones";
        }
        try {
            api.enviar(servicio, HttpMethod.PUT, "/api/desactivaciones/" + id + "/decision",
                    Datos.cuerpo(parametros));
            ra.addFlashAttribute("exito", "Solicitud resuelta.");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/desactivaciones";
    }
}
