package pe.golazo.reservas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI golazoOpenApi() {
        return new OpenAPI()
                .info(new Info().title("GolazoReservas API").version("1.0.0")
                        .description("API REST del sistema web distribuido de reserva de canchas del Complejo Deportivo El Golazo. " +
                                "Use POST /api/auth/login, copie el token y presione Authorize.")
                        .contact(new Contact().name("Grupo 7 - Soluciones Web y Aplicaciones Distribuidas")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
