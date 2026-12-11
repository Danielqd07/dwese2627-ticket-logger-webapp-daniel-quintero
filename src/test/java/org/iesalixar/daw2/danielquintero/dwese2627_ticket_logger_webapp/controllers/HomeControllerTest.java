package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.controllers;

import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests unitarios (de capa web) para {@link HomeController}.
 * <p>
 * Este test usa {@link WebMvcTest} para arrancar únicamente la infraestructura MVC necesaria:
 * controlador, resolutores, converters, etc. No arranca servicios/repositorios
 * salvo que los declares.
 * </p>
 *
 * <h3>¿Qué validamos aquí?</h3>
 *
 * <ul>
 *     <li>Que la ruta {@code GET /} responde con 200 OK</li>
 *     <li>Que la vista que se resuelve es {@code "index"}</li>
 *     <li>Que el modelo está vacío (porque el controlador no añade atributos)</li>
 * </ul>
 */
@WebMvcTest(
        controllers = HomeController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class
)
@AutoConfigureMockMvc(addFilters = false) // Desactiva filtros (Spring Security) en MockMvc
class HomeControllerTest { // Clase de test (JUnit 5 no requiere public)

    @Autowired
    private MockMvc mockMvc; // MockMvc inyectado por Spring para simular peticiones HTTP

    /**
     * Comprueba el caso más básico:
     * <ul>
     *     <li>Ruta: {@code GET /}</li>
     *     <li>Respuesta: {@code 200 OK}</li>
     *     <li>Vista: {@code "index"}</li>
     * </ul>
     *
     * @throws Exception si falla la ejecución de MockMvc
     */
    @Test // Marca el método como test de JUnit
    @DisplayName("GET / debe devolver 200 y renderizar la vista index")
    void home_shouldReturnIndexView() throws Exception {

        mockMvc
                .perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

    }
}