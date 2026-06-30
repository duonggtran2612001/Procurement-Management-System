package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RoleReq(
        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z ]+$",
                message = "Role name must contain only letters and spaces"
        )
        String role,
        @NotBlank
        String description
) {
}
