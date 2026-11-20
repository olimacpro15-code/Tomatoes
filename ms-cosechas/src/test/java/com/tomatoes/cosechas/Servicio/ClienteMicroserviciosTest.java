package com.tomatoes.cosechas.Servicio;

import com.tomatoes.cosechas.Excepciones.NegocioException;
import com.tomatoes.cosechas.Excepciones.ServicioNoDisponibleException;
import com.tomatoes.cosechas.Seguridad.UsuarioAutenticado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ClienteMicroserviciosTest {

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void consumoEnvíaJwtYRegistraLaCosechaEnLaRutaRest() {
        RestClient.Builder insumosBuilder = RestClient.builder().baseUrl("http://insumos");
        MockRestServiceServer server = MockRestServiceServer.bindTo(insumosBuilder).build();
        server.expect(requestTo("http://insumos/api/movimientos/consumo"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-supervisor"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"insumoId":"i1","cantidad":3.5,"cosechaId":"c1","observacion":"Consumo en cosecha c1"}
                        """))
                .andRespond(withSuccess("{\"id\":\"m1\"}", MediaType.APPLICATION_JSON));
        ClienteMicroservicios cliente = new ClienteMicroservicios(
                RestClient.builder().baseUrl("http://empleados").build(), insumosBuilder.build());
        autenticarSupervisor();

        assertEquals("m1", cliente.consumirInsumo("i1", 3.5, "c1").get("id"));
        server.verify();
    }

    @Test
    void consumoPropagaElErrorDeStockInsuficiente() {
        RestClient.Builder insumosBuilder = RestClient.builder().baseUrl("http://insumos");
        MockRestServiceServer server = MockRestServiceServer.bindTo(insumosBuilder).build();
        server.expect(requestTo("http://insumos/api/movimientos/consumo"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"mensaje\":\"Stock insuficiente\"}"));
        ClienteMicroservicios cliente = new ClienteMicroservicios(
                RestClient.builder().baseUrl("http://empleados").build(), insumosBuilder.build());
        autenticarSupervisor();

        NegocioException error = assertThrows(NegocioException.class,
                () -> cliente.consumirInsumo("i1", 3.5, "c1"));

        assertEquals("Stock insuficiente", error.getMessage());
        server.verify();
    }

    @Test
    void consumoTraduceLaNoDisponibilidadDelServicio() {
        RestClient.Builder insumosBuilder = RestClient.builder().baseUrl("http://insumos");
        MockRestServiceServer server = MockRestServiceServer.bindTo(insumosBuilder).build();
        server.expect(requestTo("http://insumos/api/movimientos/consumo"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        ClienteMicroservicios cliente = new ClienteMicroservicios(
                RestClient.builder().baseUrl("http://empleados").build(), insumosBuilder.build());
        autenticarSupervisor();

        assertThrows(ServicioNoDisponibleException.class,
                () -> cliente.consumirInsumo("i1", 3.5, "c1"));
        server.verify();
    }

    private void autenticarSupervisor() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(
                "u1", "supervisor@tomatoes.com", "Supervisor", "SUPERVISOR", "token-supervisor");
        var autenticacion = new UsernamePasswordAuthenticationToken(usuario, null,
                AuthorityUtils.createAuthorityList("ROLE_SUPERVISOR"));
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
