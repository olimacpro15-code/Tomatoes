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

import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasAnyRole('CONTADOR','ADMINISTRADOR','GERENTE')")
public class CuentasPorPagarWebControlador {

    private final ClienteApi api;

    public CuentasPorPagarWebControlador(ClienteApi api) {
        this.api = api;
    }

    @GetMapping("/compras/cuentas-por-pagar")
    public String listar(Model model) {
        List<Map<String, Object>> facturas = api.lista(Ms.INSUMOS, "/api/compras/cuentas-por-pagar");
        Map<String, Object> resumen = api.mapa(Ms.INSUMOS, "/api/compras/cuentas-por-pagar/resumen");
        model.addAttribute("facturas", facturas);
        model.addAttribute("facturasPendientes", resumen.getOrDefault("facturasPendientes", 0));
        model.addAttribute("totalPendiente", resumen.getOrDefault("totalPendiente", 0));
        return "compra/cuentas-por-pagar";
    }

    @PostMapping("/compras/cuentas-por-pagar/{id}/pago")
    @PreAuthorize("hasRole('CONTADOR')")
    public String pagar(@PathVariable String id, @RequestParam Map<String, String> parametros,
                        RedirectAttributes ra) {
        try {
            api.enviar(Ms.INSUMOS, HttpMethod.PUT, "/api/compras/facturas/" + id + "/pago",
                    Datos.cuerpo(parametros));
            ra.addFlashAttribute("exito", "Pago completo registrado.");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compras/cuentas-por-pagar";
    }
}
