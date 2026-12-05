package cl.duocuc.probadoresinhabilitados.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // URL relativa: desde el Swagger del Gateway (puerto 8090) las peticiones pasan por el Gateway,
                // y desde el Swagger propio del servicio van directo al servicio
                .servers(List.of(new Server().url("/").description("Servidor actual")))
                .info(new Info()
                        .title("API Microservicio de Probadores Inhabilitados - Rincón Sur")
                        .version("1.0")
                        .description("Archivo histórico de los probadores eliminados, con las personas que los usaron."));
    }
}
