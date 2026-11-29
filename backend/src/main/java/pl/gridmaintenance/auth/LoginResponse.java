package pl.gridmaintenance.auth;

import pl.gridmaintenance.user.UserResponse;

import java.time.Instant;

public record LoginResponse(UserResponse user, Instant expiresAt) {
}
