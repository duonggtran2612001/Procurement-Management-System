package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.*;
import org.mycompany.something_service.enums.Role;

import java.util.Set;

public record UserReq(
        @NotBlank
        @Pattern(
                regexp = "^[a-zA-Z\\s]+$",
                message = "must not contain special characters"
        )
        String fullName,
        @Pattern(regexp = "^[0-9]{9,11}$",message = "must be 9-11 digits")
        String phone,
        String userName,
        @NotBlank @Email
        String email,
        @NotBlank
        String password,
        @NotNull
        Set<Long> role
) {
}
