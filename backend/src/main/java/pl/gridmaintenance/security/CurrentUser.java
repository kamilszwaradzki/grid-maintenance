package pl.gridmaintenance.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import pl.gridmaintenance.common.error.UnauthorizedException;
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserRepository;

import java.util.UUID;

/**
 * The user behind the current request, loaded from the database rather than trusted from the token,
 * so an account disabled after login stops working immediately for writes.
 */
@Component
public class CurrentUser {

    private final UserRepository users;

    CurrentUser(UserRepository users) {
        this.users = users;
    }

    public User get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new UnauthorizedException("Authentication required.");
        }
        return users.findById(UUID.fromString(jwt.getSubject()))
                .filter(User::isEnabled)
                .orElseThrow(() -> new UnauthorizedException("Your account is no longer active."));
    }
}
