package com.tomatoes.insumos.Controlador;

import com.tomatoes.insumos.Dto.ResumenCuentasPorPagar;
import com.tomatoes.insumos.Entidades.FacturaProveedor;
import com.tomatoes.insumos.Servicio.FacturaProveedorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/compras/cuentas-por-pagar")
@PreAuthorize("hasAnyRole('CONTADOR','ADMINISTRADOR','GERENTE')")
public class CuentasPorPagarRestControlador {

    private final FacturaProveedorService servicio;

    public CuentasPorPagarRestControlador(FacturaProveedorService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<FacturaProveedor> listarPendientes() {
        return servicio.cuentasPorPagar();
    }

    @GetMapping("/resumen")
    public ResumenCuentasPorPagar resumen() {
        return servicio.resumenCuentasPorPagar();
    }
}
