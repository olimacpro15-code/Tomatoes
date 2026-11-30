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
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    void muestraRecibirABodegaCuandoLaOrdenEstaEmitida() throws Exception {
        autenticar("BODEGA");
        when(api.lista(Ms.INSUMOS, "/api/compras/solicitudes")).thenReturn(List.of(Map.of(
                "id", "o1", "fechaSolicitud", "2026-11-20", "insumoNombre", "Urea", "cantidad", 10.0,
                "proveedorNombre", "Proveedor", "solicitanteNombre", "Analista", "estado", "EMITIDA")));

        mvc.perform(get("/compras/solicitudes"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Recibir")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Emitir"))));
    }

    @Test
    void explicaABodegaCuandoLaSolicitudAunNoSeEmite() throws Exception {
        autenticar("BODEGA");
        when(api.lista(Ms.INSUMOS, "/api/compras/solicitudes")).thenReturn(List.of(Map.of(
                "id", "o1", "fechaSolicitud", "2026-11-20", "insumoNombre", "Urea", "cantidad", 10.0,
                "proveedorNombre", "Proveedor", "solicitanteNombre", "Analista", "estado", "SOLICITADA")));

        mvc.perform(get("/compras/solicitudes"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Pendiente de emisión por Compras")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Recibir"))));
    }

    @Test
    void muestraLasVistasDeSoloLecturaAInspectorTecnicoYContador() throws Exception {
        autenticar("INSPECTOR_CALIDAD");
        mvc.perform(get("/lotes")).andExpect(status().isOk());

        autenticar("TECNICO_AGRONOMO");
        mvc.perform(get("/insumos")).andExpect(status().isOk());
        mvc.perform(get("/reportes/produccion")).andExpect(status().isOk());

        autenticar("CONTADOR");
        mvc.perform(get("/movimientos")).andExpect(status().isOk());
    }

    @Test
    void muestraEnInicioLosFlujosDeLosCincoRolesNuevos() throws Exception {
        autenticar("ANALISTA_COMPRAS");
        mvc.perform(get("/inicio").principal(SecurityContextHolder.getContext().getAuthentication()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Solicitudes de compra")));

        autenticar("RESPONSABLE_TALENTO_HUMANO");
        mvc.perform(get("/inicio").principal(SecurityContextHolder.getContext().getAuthentication()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aprobar jornadas")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("href=\"/reportes/produccion\""))));

        autenticar("INSPECTOR_CALIDAD");
        mvc.perform(get("/inicio").principal(SecurityContextHolder.getContext().getAuthentication()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("inspecciones")));

        autenticar("CONTADOR");
        mvc.perform(get("/inicio").principal(SecurityContextHolder.getContext().getAuthentication()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Facturas de proveedores")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Tarifas por hora")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Costos por lote y periodo")));

        autenticar("TECNICO_AGRONOMO");
        mvc.perform(get("/inicio").principal(SecurityContextHolder.getContext().getAuthentication()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Visitas técnicas")));
    }

    @Test
    void ocultaProveedoresInactivosEnFormulariosDeInsumosYCompras() throws Exception {
        when(api.lista(Ms.INSUMOS, "/api/proveedores")).thenReturn(List.of(
                Map.of("id", "p1", "nombre", "Proveedor activo", "estado", "ACTIVO"),
                Map.of("id", "p2", "nombre", "Proveedor inactivo", "estado", "INACTIVO")));

        autenticar("BODEGA");
        mvc.perform(get("/insumos/nuevo"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Proveedor activo")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Proveedor inactivo"))));

        autenticar("ANALISTA_COMPRAS");
        mvc.perform(get("/compras/solicitudes/nueva"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Proveedor activo")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Proveedor inactivo"))));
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

    @Test
    void renderizaCuentasPorPagarConFacturaPendiente() throws Exception {
        autenticar("CONTADOR");
        when(api.lista(Ms.INSUMOS, "/api/compras/cuentas-por-pagar")).thenReturn(List.of(Map.of(
                "id", "f1", "numeroFactura", "FAC-51", "proveedorNombre", "Proveedor",
                "fechaFactura", "2026-11-25", "monto", new BigDecimal("45000"))));
        when(api.mapa(Ms.INSUMOS, "/api/compras/cuentas-por-pagar/resumen")).thenReturn(Map.of(
                "facturasPendientes", 1, "totalPendiente", new BigDecimal("45000")));

        mvc.perform(get("/compras/cuentas-por-pagar"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("FAC-51")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pagar total")));
    }

    @Test
    void renderizaVisitasTecnicas() throws Exception {
        autenticar("TECNICO_AGRONOMO");
        when(api.lista(Ms.COSECHAS, "/api/visitas-tecnicas")).thenReturn(List.of(Map.of(
                "fecha", "2026-11-25", "loteNombre", "Norte", "tecnicoNombre", "Santiago",
                "hallazgos", "Plaga", "recomendaciones", "Control biológico")));

        mvc.perform(get("/visitas-tecnicas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Control biológico")));
    }

    @Test
    void renderizaSolicitudesPendientesDeDesactivacion() throws Exception {
        autenticar("ADMINISTRADOR");
        when(api.lista(eq(Ms.EMPLEADOS), eq("/api/desactivaciones"), anyMap())).thenReturn(List.of(Map.of(
                "id", "s1", "tipoEntidad", "EMPLEADO", "entidadNombre", "Ana Rojas",
                "motivo", "Fin de contrato", "solicitanteNombre", "Admin 1", "fechaSolicitud", "2026-11-25")));

        mvc.perform(get("/desactivaciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Fin de contrato")));
    }

    @Test
    void consolidaInsumosYManoDeObraYSeparaJornadasSinCosecha() throws Exception {
        autenticar("CONTADOR");
        when(api.lista(Ms.COSECHAS, "/api/reportes/costos-cosecha")).thenReturn(List.of(
                Map.of("cosechaId", "c1", "loteId", "l1", "lote", "Norte"),
                Map.of("cosechaId", "c2", "loteId", "l2", "lote", "Sur")));
        when(api.lista(eq(Ms.COSECHAS), eq("/api/reportes/costos-cosecha"), anyMap())).thenReturn(List.of(
                Map.of("cosechaId", "c1", "loteId", "l1", "lote", "Norte", "costoInsumos", 125.0)));
        when(api.lista(eq(Ms.EMPLEADOS), eq("/api/jornadas/reporte-costos-cosecha"), anyMap())).thenReturn(List.of(
                Map.of("cosechaId", "c1", "costoTotal", new BigDecimal("50000.00"), "totalHoras", 4, "jornadas", 1),
                Map.of("costoTotal", new BigDecimal("25000.00"), "totalHoras", 2, "jornadas", 1)));

        mvc.perform(get("/reportes/costos-operativos"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("50.125")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("25.000")));
    }

    @Test
    void aplicaMatrizDePermisosAFlujosNuevosParaLosDiezRoles() throws Exception {
        Set<String> todos = Set.of("ADMINISTRADOR", "GERENTE", "SUPERVISOR", "BODEGA", "OPERARIO",
                "ANALISTA_COMPRAS", "RESPONSABLE_TALENTO_HUMANO", "INSPECTOR_CALIDAD", "CONTADOR", "TECNICO_AGRONOMO");
        when(api.mapa(Ms.INSUMOS, "/api/compras/cuentas-por-pagar/resumen")).thenReturn(Map.of(
                "facturasPendientes", 0, "totalPendiente", BigDecimal.ZERO));

        verificarPermisos("/compras/cuentas-por-pagar", Set.of("ADMINISTRADOR", "GERENTE", "CONTADOR"), todos);
        verificarPermisos("/visitas-tecnicas", Set.of("ADMINISTRADOR", "GERENTE", "SUPERVISOR", "TECNICO_AGRONOMO"), todos);
        verificarPermisos("/visitas-tecnicas/nueva", Set.of("TECNICO_AGRONOMO"), todos);
        verificarPermisos("/desactivaciones", Set.of("ADMINISTRADOR"), todos);
        verificarPermisos("/reportes/costos-operativos", Set.of("ADMINISTRADOR", "GERENTE", "CONTADOR"), todos);
        verificarPermisosPost("/compras/cuentas-por-pagar/f1/pago", Set.of("CONTADOR"), todos,
                Map.of("fechaPago", "2026-11-25", "metodoPago", "Transferencia", "referenciaPago", "TRX-52"));
        verificarPermisosPost("/compras/solicitudes/o1/recibir", Set.of("BODEGA"), todos, Map.of());
        verificarPermisosPost("/visitas-tecnicas", Set.of("TECNICO_AGRONOMO"), todos,
                Map.of("loteId", "l1", "fecha", "2026-11-25", "hallazgos", "Hallazgo",
                        "recomendaciones", "Recomendación"));
        verificarPermisosPost("/empleados/e1/desactivar", Set.of("ADMINISTRADOR"), todos, Map.of("motivo", "Cierre"));
        verificarPermisosPost("/insumos/i1/desactivar", Set.of("BODEGA"), todos, Map.of("motivo", "Cierre"));
        verificarPermisosPost("/lotes/l1/desactivar", Set.of("SUPERVISOR"), todos, Map.of("motivo", "Cierre"));
        verificarPermisosPost("/desactivaciones/EMPLEADO/s1/decision", Set.of("ADMINISTRADOR"), todos,
                Map.of("estado", "RECHAZADA"));
    }

    private void verificarPermisos(String ruta, Set<String> permitidos, Set<String> roles) throws Exception {
        for (String rol : roles) {
            autenticar(rol);
            if (permitidos.contains(rol)) {
                mvc.perform(get(ruta)).andExpect(status().isOk());
            } else {
                assertThrows(Exception.class, () -> mvc.perform(get(ruta)));
            }
        }
    }

    private void verificarPermisosPost(String ruta, Set<String> permitidos, Set<String> roles,
                                       Map<String, String> parametros) throws Exception {
        for (String rol : roles) {
            autenticar(rol);
            if (permitidos.contains(rol)) {
                var solicitud = post(ruta);
                parametros.forEach(solicitud::param);
                mvc.perform(solicitud).andExpect(status().is3xxRedirection());
            } else {
                assertThrows(Exception.class, () -> {
                    var solicitud = post(ruta);
                    parametros.forEach(solicitud::param);
                    mvc.perform(solicitud);
                });
            }
        }
    }

    private void autenticar(String rol) {
        UsuarioSesion usuario = new UsuarioSesion("u1", rol.toLowerCase() + "@tomatoes.com", "Usuario", rol, "token");
        var autenticacion = new UsernamePasswordAuthenticationToken(usuario, null,
                AuthorityUtils.createAuthorityList("ROLE_" + rol));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
