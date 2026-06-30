package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PermissionReq(
        @NotBlank
        @Pattern(
                regexp = "^[^\\d\\s]+$",
                message = "Permission name must contain only letters and special characters"
        )
        String permission,
        String description
) {}
