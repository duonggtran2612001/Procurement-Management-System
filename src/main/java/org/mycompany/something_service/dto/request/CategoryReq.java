package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CategoryReq(
        @NotBlank
        @Pattern(
                regexp = "^[a-zA-Z\\s]+$",
                message = "Name must not contain special characters"
        )
        String name,
        String description,
        @NotNull
        Boolean is_active
) {
}
