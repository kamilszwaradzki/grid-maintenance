package pl.gridmaintenance.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.gridmaintenance.common.error.UnauthorizedException;
import pl.gridmaintenance.security.AuthCookies;
import pl.gridmaintenance.security.CurrentUser;
import pl.gridmaintenance.security.TokenService;
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserRepository;
import pl.gridmaintenance.user.UserResponse;
import pl.gridmaintenance.user.UserService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Login sets an HttpOnly cookie that authenticates later requests")
class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final UserService userService;
    private final TokenService tokenService;
    private final AuthCookies cookies;
    private final CurrentUser currentUser;

    AuthController(AuthenticationManager authenticationManager, UserRepository users, UserService userService,
                   TokenService tokenService, AuthCookies cookies, CurrentUser currentUser) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.userService = userService;
        this.tokenService = tokenService;
        this.cookies = cookies;
        this.currentUser = currentUser;
    }

    @PostMapping("/login")
    @Operation(summary = "Log in; the response sets the GM_ACCESS_TOKEN cookie")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String email = UserService.normalizeEmail(request.email());
        try {
            authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException ex) {
            // one message for unknown email, wrong password and disabled account: no account enumeration
            throw new UnauthorizedException("Invalid email or password.");
        }
        User user = users.findByEmail(email).orElseThrow();
        TokenService.IssuedToken token = tokenService.issue(user);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.create(token).toString())
                .body(new LoginResponse(UserResponse.from(user), token.expiresAt()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Remove the auth cookie")
    ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookies.clear().toString()).build();
    }

    @GetMapping("/me")
    @Operation(summary = "The logged-in user")
    UserResponse me() {
        return UserResponse.from(currentUser.get());
    }

    @PostMapping("/password")
    @Operation(summary = "Change your own password")
    ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(currentUser.get(), request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}
