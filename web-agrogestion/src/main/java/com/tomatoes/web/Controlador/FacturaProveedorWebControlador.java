package com.tomatoes.web.Controlador;

import com.tomatoes.web.Excepciones.ApiException;
import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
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
@PreAuthorize("hasRole('CONTADOR')")
public class FacturaProveedorWebControlador {

    private final ClienteApi api;

    public FacturaProveedorWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/compras/facturas")
    public String listar(Model model) {
        model.addAttribute("facturas", api.lista(Ms.INSUMOS, "/api/compras/facturas"));
        return "compra/facturas";
    }

    @GetMapping("/compras/facturas/nueva")
    public String nueva(Model model) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("fechaFactura", Datos.hoyTexto());
        return formulario(model, datos, null);
    }

    @PostMapping("/compras/facturas")
    public String crear(@RequestParam Map<String, String> parametros, Model model, RedirectAttributes ra) {
        Map<String, Object> cuerpo = Datos.cuerpo(parametros);
        try {
            api.enviar(Ms.INSUMOS, HttpMethod.POST, "/api/compras/facturas", cuerpo);
            ra.addFlashAttribute("exito", "Factura registrada correctamente.");
            return "redirect:/compras/facturas";
        } catch (ApiException e) {
            return formulario(model, cuerpo, e);
        }
    }

    private String formulario(Model model, Map<String, Object> datos, ApiException e) {
        model.addAttribute("factura", datos);
        model.addAttribute("ordenes", api.lista(Ms.INSUMOS, "/api/compras/solicitudes",
                Datos.filtro("estado", "RECIBIDA")));
        if (e != null) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("errores", e.getErrores());
        }
        return "compra/factura-form";
    }
}
