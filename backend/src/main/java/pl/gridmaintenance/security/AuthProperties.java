package pl.gridmaintenance.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("app.auth")
public record AuthProperties(
        @NotBlank @Size(min = 32, message = "must be at least 32 characters (256 bits for HS256)")
        String jwtSecret,

        @NotNull
        Duration tokenTtl,

        boolean secureCookie) {
}
