package com.tomatoes.web;

import com.tomatoes.web.Seguridad.UsuarioSesion;
import com.tomatoes.web.Servicio.ClienteApi;
import com.tomatoes.web.Servicio.ClienteApi.Ms;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class Sprint3ViewTest {

    @Autowired MockMvc mvc;
    @MockBean ClienteApi api;

    @BeforeEach
    void prepararApi() {
        when(api.lista(any(Ms.class), anyString())).thenReturn(List.of());
        when(api.lista(any(Ms.class), anyString(), anyMap())).thenReturn(List.of());
    }

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void renderizaVistaDeFacturasParaContador() throws Exception {
        autenticar("CONTADOR");
        when(api.lista(Ms.INSUMOS, "/api/compras/facturas")).thenReturn(List.of(Map.of(
                "fechaFactura", "2026-11-20", "numeroFactura", "FAC-42", "proveedorNombre", "Proveedor",
                "ordenCompraId", "o1", "monto", new BigDecimal("125000.00"), "contadorNombre", "Gabriela")));

        mvc.perform(get("/compras/facturas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("FAC-42")));
    }

    @Test
    void renderizaFormularioDeFacturaConOrdenRecibida() throws Exception {
        autenticar("CONTADOR");
        when(api.lista(eq(Ms.INSUMOS), eq("/api/compras/solicitudes"), anyMap())).thenReturn(List.of(Map.of(
                "id", "o1", "insumoNombre", "Urea", "proveedorNombre", "Proveedor", "cantidad", 10.0)));

        mvc.perform(get("/compras/facturas/nueva"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Urea")));
    }

    @Test
    void renderizaVistaDeRevisionDeJornadasParaTalentoHumano() throws Exception {
        autenticar("RESPONSABLE_TALENTO_HUMANO");
        Map<String, Object> jornada = new HashMap<>();
        jornada.put("id", "j1");
        jornada.put("fecha", "2026-11-20");
        jornada.put("empleadoId", "e1");
        jornada.put("labor", "Riego");
        jornada.put("horas", 8.0);
        jornada.put("estadoRevision", "PENDIENTE");
        jornada.put("observacionRevision", null);
        jornada.put("revisorNombre", null);
        jornada.put("fechaRevision", null);
        when(api.lista(Ms.EMPLEADOS, "/api/jornadas")).thenReturn(List.of(jornada));

        mvc.perform(get("/jornadas/revision"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aprobar")));
    }

    @Test
    void renderizaReporteDeCostosDeManoDeObra() throws Exception {
        autenticar("CONTADOR");
        when(api.lista(eq(Ms.EMPLEADOS), eq("/api/jornadas/reporte-costos"), anyMap())).thenReturn(List.of(Map.of(
                "empleado", "Ana Rojas", "totalHoras", 8.0, "jornadas", 1,
                "tarifaHoraVigente", new BigDecimal("12500"), "costoTotal", new BigDecimal("100000.00"))));

        mvc.perform(get("/reportes/costos-mano-obra"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ana Rojas")));
    }

    @Test
    void renderizaDetalleDeCosechaParaInspeccion() throws Exception {
        autenticar("INSPECTOR_CALIDAD");
        Map<String, Object> cosecha = new HashMap<>();
        cosecha.put("id", "c1");
        cosecha.put("loteId", "l1");
        cosecha.put("estado", "EN_CURSO");
        cosecha.put("estadoInspeccion", "PENDIENTE");
        cosecha.put("fechaInicio", "2026-11-20");
        cosecha.put("fechaFin", null);
        cosecha.put("cantidadKg", null);
        cosecha.put("calidad", null);
        cosecha.put("inspectorNombre", null);
        cosecha.put("observacionCalidad", null);
        cosecha.put("empleadosIds", List.of());
        cosecha.put("insumosUsados", List.of());
        when(api.mapa(Ms.COSECHAS, "/api/cosechas/c1")).thenReturn(cosecha);
        when(api.mapa(Ms.COSECHAS, "/api/lotes/l1")).thenReturn(Map.of(
                "id", "l1", "nombre", "Lote norte", "cultivo", "Tomate", "areaHectareas", 1.0, "ubicacion", "Norte"));

        mvc.perform(get("/cosechas/c1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Inspección de calidad")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Guardar inspección")));
    }

    @Test
    void renderizaReporteDeCostoPorCosecha() throws Exception {
        autenticar("GERENTE");
        when(api.lista(eq(Ms.COSECHAS), eq("/api/reportes/produccion"), anyMap())).thenReturn(List.of(new HashMap<>(Map.of(
                "loteId", "l1", "lote", "Lote norte", "cultivo", "Tomate", "cosechas", 1,
                "totalKg", 25.0, "costoInsumos", 125.0))));
        when(api.lista(eq(Ms.COSECHAS), eq("/api/lotes"))).thenReturn(List.of(Map.of(
                "id", "l1", "nombre", "Lote norte", "areaHectareas", 1.0)));
        when(api.lista(eq(Ms.COSECHAS), eq("/api/reportes/costos-cosecha"), anyMap())).thenReturn(List.of(Map.of(
                "lote", "Lote norte", "fechaInicio", "2026-11-01", "fechaFin", "2026-11-10",
                "cantidadKg", 25.0, "costoInsumos", 125.0)));

        mvc.perform(get("/reportes/produccion"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("125")));
    }

    private void autenticar(String rol) {
        UsuarioSesion usuario = new UsuarioSesion("u1", rol.toLowerCase() + "@tomatoes.com", "Usuario", rol, "token");
        var autenticacion = new UsernamePasswordAuthenticationToken(usuario, null,
                AuthorityUtils.createAuthorityList("ROLE_" + rol));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
