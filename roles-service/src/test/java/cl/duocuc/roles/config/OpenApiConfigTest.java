package cl.duocuc.roles.config;

import org.junit.jupiter.api.Test;
import io.swagger.v3.oas.models.OpenAPI;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OpenApiConfigTest {

    @Test
    void testCustomOpenAPI() {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI openApi = config.customOpenAPI();
        assertNotNull(openApi);
        // Servidor relativo para que el Swagger del Gateway envíe las peticiones a través del Gateway
        assertEquals("/", openApi.getServers().get(0).getUrl());
    }
}