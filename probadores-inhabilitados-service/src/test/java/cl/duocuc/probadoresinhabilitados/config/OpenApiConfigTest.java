package cl.duocuc.probadoresinhabilitados.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OpenApiConfigTest {

    @Test
    void customOpenAPI_DefineTituloYVersion() {
        OpenAPI api = new OpenApiConfig().customOpenAPI();

        assertNotNull(api.getInfo());
        assertEquals("1.0", api.getInfo().getVersion());
        assertEquals("API Microservicio de Probadores Inhabilitados - Rincón Sur", api.getInfo().getTitle());
        // Servidor relativo para que el Swagger del Gateway envíe las peticiones a través del Gateway
        assertEquals("/", api.getServers().get(0).getUrl());
    }
}
