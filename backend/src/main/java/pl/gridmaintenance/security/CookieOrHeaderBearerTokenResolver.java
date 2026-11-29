package pl.gridmaintenance.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;

import java.util.Arrays;
import java.util.Set;

/** Browser clients send the token in the auth cookie, API clients in the Authorization header. */
class CookieOrHeaderBearerTokenResolver implements BearerTokenResolver {

    // An expired cookie must not block the very endpoints that replace or remove it.
    private static final Set<String> IGNORED_PATHS = Set.of("/api/auth/login", "/api/auth/logout", "/api/system/info");

    private final DefaultBearerTokenResolver headerResolver = new DefaultBearerTokenResolver();

    @Override
    public String resolve(HttpServletRequest request) {
        if (IGNORED_PATHS.contains(request.getRequestURI())) {
            return null;
        }
        String fromHeader = headerResolver.resolve(request);
        if (fromHeader != null) {
            return fromHeader;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(cookie -> AuthCookies.NAME.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> !value.isBlank())
                .findFirst()
                .orElse(null);
    }
}
