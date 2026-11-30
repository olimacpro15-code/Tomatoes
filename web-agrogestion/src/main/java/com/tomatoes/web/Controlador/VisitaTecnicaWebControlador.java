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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasAnyRole('TECNICO_AGRONOMO','SUPERVISOR','GERENTE','ADMINISTRADOR')")
public class VisitaTecnicaWebControlador {

    private final ClienteApi api;

    public VisitaTecnicaWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/visitas-tecnicas")
    public String listar(Model model) {
        model.addAttribute("visitas", api.lista(Ms.COSECHAS, "/api/visitas-tecnicas"));
        return "visita-tecnica/lista";
    }

    @GetMapping("/visitas-tecnicas/nueva")
    @PreAuthorize("hasRole('TECNICO_AGRONOMO')")
    public String nueva(Model model) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("fecha", Datos.hoyTexto());
        return formulario(model, datos, null);
    }

    @PostMapping("/visitas-tecnicas")
    @PreAuthorize("hasRole('TECNICO_AGRONOMO')")
    public String registrar(@RequestParam Map<String, String> parametros, Model model, RedirectAttributes ra) {
        Map<String, Object> cuerpo = Datos.cuerpo(parametros);
        try {
            api.enviar(Ms.COSECHAS, HttpMethod.POST, "/api/visitas-tecnicas", cuerpo);
            ra.addFlashAttribute("exito", "Visita técnica registrada.");
            return "redirect:/visitas-tecnicas";
        } catch (ApiException e) {
            return formulario(model, cuerpo, e);
        }
    }

    private String formulario(Model model, Map<String, Object> datos, ApiException error) {
        List<Map<String, Object>> lotes = api.lista(Ms.COSECHAS, "/api/lotes", Datos.filtro("estado", "ACTIVO"));
        model.addAttribute("visita", datos);
        model.addAttribute("lotes", lotes);
        model.addAttribute("cosechas", api.lista(Ms.COSECHAS, "/api/cosechas"));
        if (error != null) {
            model.addAttribute("error", error.getMessage());
            model.addAttribute("errores", error.getErrores());
        }
        return "visita-tecnica/form";
    }
}
