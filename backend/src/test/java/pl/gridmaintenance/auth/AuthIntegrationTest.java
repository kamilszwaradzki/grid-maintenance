package pl.gridmaintenance.auth;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.ResultActions;
import pl.gridmaintenance.IntegrationTest;
import pl.gridmaintenance.security.AuthCookies;
import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.UpdateUserRequest;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest extends IntegrationTest {

    @Autowired
    JwtEncoder jwtEncoder;

    @Test
    void loginSetsHardenedCookieThatAuthenticatesLaterRequests() throws Exception {
        String setCookie = login("tech@test.local", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("tech@test.local"))
                .andExpect(jsonPath("$.user.role").value("TECHNICIAN"))
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(setCookie).contains(AuthCookies.NAME + "=", "HttpOnly", "Secure", "SameSite=Strict", "Path=/api");

        anonymousMvc.perform(get("/api/auth/me").cookie(new Cookie(AuthCookies.NAME, tokenFrom(setCookie))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Tia Tech"));
    }

    @Test
    void acceptsTheTokenInTheAuthorizationHeader() throws Exception {
        String token = tokenFrom(login("manager@test.local", PASSWORD).andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE));

        anonymousMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("MANAGER"));
    }

    @Test
    void emailIsCaseInsensitive() throws Exception {
        login("  Tech@Test.LOCAL ", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordUnknownEmailAndDisabledAccountLookTheSame() throws Exception {
        userService.update(otherTechnician.getId(),
                new UpdateUserRequest("Teo Tech", Role.TECHNICIAN, false, otherTechnician.getVersion()), admin);

        for (var credentials : List.of(
                List.of("tech@test.local", "wrong-password-123"),
                List.of("nobody@test.local", PASSWORD),
                List.of("tech2@test.local", PASSWORD))) {
            login(credentials.get(0), credentials.get(1))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Invalid email or password."))
                    .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
        }
    }

    @Test
    void disablingAnAccountRevokesItsExistingToken() throws Exception {
        String token = tokenFrom(login("tech@test.local", PASSWORD).andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE));
        userService.update(technician.getId(),
                new UpdateUserRequest("Tia Tech", Role.TECHNICIAN, false, technician.getVersion()), admin);

        anonymousMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Your account is no longer active."));
    }

    @Test
    void rejectsRequestsWithoutToken() throws Exception {
        anonymousMvc.perform(get("/api/sites"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Authentication required."));
    }

    @Test
    void rejectsTamperedToken() throws Exception {
        String token = tokenFrom(login("tech@test.local", PASSWORD).andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE));
        String[] parts = token.split("\\.");
        String forged = parts[0] + "." + parts[1] + "." + new StringBuilder(parts[2]).reverse();

        anonymousMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        Instant past = Instant.now().minus(Duration.ofHours(9));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("grid-maintenance")
                .subject(technician.getId().toString())
                .issuedAt(past)
                .expiresAt(past.plus(Duration.ofHours(8)))
                .claim("roles", List.of("TECHNICIAN"))
                .build();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        anonymousMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anExpiredCookieDoesNotBlockLoggingInAgain() throws Exception {
        anonymousMvc.perform(post("/api/auth/login")
                        .cookie(new Cookie(AuthCookies.NAME, "expired.or.garbage"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("tech@test.local", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void logoutClearsTheCookie() throws Exception {
        String setCookie = anonymousMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(setCookie).contains(AuthCookies.NAME + "=;", "Max-Age=0");
    }

    @Test
    void changesOwnPasswordOnlyWithTheCurrentOne() throws Exception {
        mvc.perform(post("/api/auth/password").with(as(technician)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"wrong-password-123\", \"newPassword\": \"a-brand-new-password\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("currentPassword"));

        mvc.perform(post("/api/auth/password").with(as(technician)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"%s\", \"newPassword\": \"a-brand-new-password\"}".formatted(PASSWORD)))
                .andExpect(status().isNoContent());

        login("tech@test.local", "a-brand-new-password").andExpect(status().isOk());
        login("tech@test.local", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsTooShortNewPassword() throws Exception {
        mvc.perform(post("/api/auth/password").with(as(technician)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"%s\", \"newPassword\": \"short\"}".formatted(PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("newPassword"));
    }

    private ResultActions login(String email, String password) throws Exception {
        return anonymousMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, password)));
    }

    private static String loginJson(String email, String password) {
        return "{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password);
    }

    private static String tokenFrom(String setCookieHeader) {
        return setCookieHeader.substring(setCookieHeader.indexOf('=') + 1, setCookieHeader.indexOf(';'));
    }
}
