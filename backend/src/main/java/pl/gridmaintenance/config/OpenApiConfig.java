package pl.gridmaintenance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI gridMaintenanceOpenApi(@Value("${app.version:dev}") String version) {
        return new OpenAPI().info(new Info()
                .title("Grid Maintenance API")
                .version(version)
                .description("""
                        Failure reports and inspections of power-grid infrastructure.
                        Errors are returned as RFC 9457 `application/problem+json`."""));
    }
}
