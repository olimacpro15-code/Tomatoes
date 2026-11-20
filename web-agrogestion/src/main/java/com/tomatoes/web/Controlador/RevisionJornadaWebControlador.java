package com.tomatoes.web.Controlador;

import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import com.tomatoes.web.Servicio.CatalogoService;
import com.tomatoes.web.Util.Accion;
import com.tomatoes.web.Util.Datos;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@PreAuthorize("hasRole('RESPONSABLE_TALENTO_HUMANO')")
public class RevisionJornadaWebControlador {

    private final ClienteApi api;
    private final CatalogoService catalogo;

    public RevisionJornadaWebControlador(ClienteApi api, CatalogoService catalogo) {
        this.api = api;
        this.catalogo = catalogo;
    }

    @GetMapping("/jornadas/revision")
    public String listar(Model model) {
        model.addAttribute("jornadas", api.lista(Ms.EMPLEADOS, "/api/jornadas"));
        model.addAttribute("empleados", catalogo.nombresEmpleados());
        return "jornada/revision";
    }

    @PostMapping("/jornadas/{id}/revision")
    public String revisar(@PathVariable String id, @RequestParam Map<String, String> parametros,
                          RedirectAttributes ra) {
        Map<String, Object> cuerpo = Datos.cuerpo(parametros);
        return Accion.hacer(ra, "/jornadas/revision",
                () -> api.enviar(Ms.EMPLEADOS, HttpMethod.PUT, "/api/jornadas/" + id + "/revision", cuerpo),
                "Revisión de jornada guardada.");
    }
}
