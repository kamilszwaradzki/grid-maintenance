package pl.gridmaintenance.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.gridmaintenance.user.PasswordPolicy;

public record ChangePasswordRequest(
        @NotBlank
        String currentPassword,

        @NotNull @Size(min = PasswordPolicy.MIN_LENGTH, max = PasswordPolicy.MAX_LENGTH)
        String newPassword) {
}
