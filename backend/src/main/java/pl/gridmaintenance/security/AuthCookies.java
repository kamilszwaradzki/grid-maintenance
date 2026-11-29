package pl.gridmaintenance.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * The JWT travels in an HttpOnly cookie, so JavaScript (and therefore an XSS payload) cannot read it.
 * SameSite=Strict keeps the browser from sending it on cross-site requests, which is the CSRF defence.
 */
@Component
public class AuthCookies {

    public static final String NAME = "GM_ACCESS_TOKEN";
    private static final String PATH = "/api";

    private final AuthProperties properties;
    private final Clock clock;

    AuthCookies(AuthProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public ResponseCookie create(TokenService.IssuedToken token) {
        return base(token.value())
                .maxAge(Duration.between(Instant.now(clock), token.expiresAt()))
                .build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(properties.secureCookie())
                .sameSite("Strict")
                .path(PATH);
    }
}
