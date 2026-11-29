package pl.gridmaintenance.site;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pl.gridmaintenance.common.validation.OnUpdate;

public record SiteRequest(
        @NotBlank @Size(max = 32)
        @Pattern(regexp = "[A-Z0-9-]+", message = "must contain only uppercase letters, digits and hyphens")
        String code,

        @NotBlank @Size(max = 200)
        String name,

        @NotNull
        SiteType type,

        @NotNull @Positive @Max(1000)
        Integer voltageKv,

        @Size(max = 300)
        String address,

        @NotNull(groups = OnUpdate.class)
        Long version) {
}
