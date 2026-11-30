package com.tomatoes.web.Controlador;

import com.tomatoes.web.Excepciones.ApiException;
import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import com.tomatoes.web.Util.Accion;
import com.tomatoes.web.Util.Datos;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@PreAuthorize("hasAnyRole('ANALISTA_COMPRAS','BODEGA','ADMINISTRADOR')")
public class CompraWebControlador {

    private static final String ANALISTA_COMPRAS = "hasRole('ANALISTA_COMPRAS')";
    private final ClienteApi api;

    public CompraWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/compras/solicitudes")
    public String listar(Model model) {
        model.addAttribute("solicitudes", api.lista(Ms.INSUMOS, "/api/compras/solicitudes"));
        return "compra/solicitudes";
    }

    @GetMapping("/compras/solicitudes/nueva")
    @PreAuthorize(ANALISTA_COMPRAS)
    public String nueva(@RequestParam(required = false) String insumoId, Model model) {
        return formulario(model, new LinkedHashMap<>(), insumoId, null);
    }

    @PostMapping("/compras/solicitudes")
    @PreAuthorize(ANALISTA_COMPRAS)
    public String crear(@RequestParam Map<String, String> parametros, Model model, RedirectAttributes ra) {
        Map<String, Object> cuerpo = Datos.cuerpo(parametros, "cantidad");
        try {
            api.enviar(Ms.INSUMOS, HttpMethod.POST, "/api/compras/solicitudes", cuerpo);
            ra.addFlashAttribute("exito", "Solicitud de compra creada correctamente.");
            return "redirect:/compras/solicitudes";
        } catch (ApiException e) {
            return formulario(model, cuerpo, String.valueOf(cuerpo.get("insumoId")), e);
        }
    }

    @PostMapping("/compras/solicitudes/{id}/emitir")
    @PreAuthorize(ANALISTA_COMPRAS)
    public String emitir(@PathVariable String id, RedirectAttributes ra) {
        return Accion.hacer(ra, "/compras/solicitudes",
                () -> api.accion(Ms.INSUMOS, HttpMethod.PUT, "/api/compras/solicitudes/" + id + "/emitir"),
                "Orden de compra emitida.");
    }

    @PostMapping("/compras/solicitudes/{id}/cancelar")
    @PreAuthorize(ANALISTA_COMPRAS)
    public String cancelar(@PathVariable String id, RedirectAttributes ra) {
        return Accion.hacer(ra, "/compras/solicitudes",
                () -> api.accion(Ms.INSUMOS, HttpMethod.PUT, "/api/compras/solicitudes/" + id + "/cancelar"),
                "Orden de compra cancelada.");
    }

    @PostMapping("/compras/solicitudes/{id}/recibir")
    @PreAuthorize("hasRole('BODEGA')")
    public String recibir(@PathVariable String id, RedirectAttributes ra) {
        return Accion.hacer(ra, "/compras/solicitudes",
                () -> api.accion(Ms.INSUMOS, HttpMethod.PUT, "/api/compras/solicitudes/" + id + "/recibir"),
                "Recepción registrada y stock actualizado.");
    }

    private String formulario(Model model, Map<String, Object> datos, String insumoId, ApiException e) {
        var insumos = api.lista(Ms.INSUMOS, "/api/insumos/stock-bajo");
        model.addAttribute("solicitud", datos);
        model.addAttribute("insumoId", insumoId);
        model.addAttribute("insumos", insumos);
        model.addAttribute("proveedores", api.lista(Ms.INSUMOS, "/api/proveedores").stream()
                .filter(p -> !"INACTIVO".equals(p.get("estado"))).toList());
        Object proveedorSugerido = datos.get("proveedorId");
        if (proveedorSugerido == null && insumoId != null) {
            proveedorSugerido = insumos.stream()
                    .filter(i -> insumoId.equals(String.valueOf(i.get("id"))))
                    .map(i -> i.get("proveedorId"))
                    .findFirst()
                    .orElse(null);
        }
        model.addAttribute("proveedorSugerido", proveedorSugerido);
        if (e != null) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("errores", e.getErrores());
        }
        return "compra/form";
    }
}
