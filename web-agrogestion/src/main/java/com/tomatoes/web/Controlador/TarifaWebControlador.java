package com.tomatoes.web.Controlador;

import com.tomatoes.web.Excepciones.ApiException;
import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/tarifas-hora")
@PreAuthorize("hasRole('CONTADOR')")
public class TarifaWebControlador {

    private final ClienteApi api;

    public TarifaWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empleados", api.lista(Ms.EMPLEADOS, "/api/empleados/tarifas-hora"));
        return "empleado/tarifas";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable String id, @RequestParam String tarifaHora, RedirectAttributes ra) {
        final BigDecimal tarifa;
        try {
            tarifa = new BigDecimal(tarifaHora.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            ra.addFlashAttribute("error", "Ingrese una tarifa por hora válida.");
            return "redirect:/tarifas-hora";
        }

        try {
            api.enviar(Ms.EMPLEADOS, HttpMethod.PUT, "/api/empleados/" + id + "/tarifa-hora",
                    Map.of("tarifaHora", tarifa));
            ra.addFlashAttribute("exito", "Tarifa por hora actualizada.");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
            if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                ra.addFlashAttribute("errores", e.getErrores());
            }
        }
        return "redirect:/tarifas-hora";
    }
}
