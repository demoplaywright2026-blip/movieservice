package in.stackroute.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Central OpenAPI / Swagger configuration for Movie-Service.
 * <p>
 * Swagger UI:      http://localhost:8082/swagger-ui.html
 * OpenAPI JSON:    http://localhost:8082/v3/api-docs
 * OpenAPI YAML:    http://localhost:8082/v3/api-docs.yaml
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Movie Service API",
                version = "1.0.0",
                description = "CRUD operations for managing the movie catalog: create, fetch, " +
                        "filter by genre, update and delete movies.",
                contact = @Contact(name = "Stackroute Platform Team")
        ),
        servers = {
                @Server(url = "http://localhost:8082", description = "Local development"),
                @Server(url = "http://movie-service:8082", description = "Docker network (internal)")
        }
)
public class OpenApiConfig {
}
