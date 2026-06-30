package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ResendVerificationReq(
        @NotBlank @Email
        String email
) {
}
