package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.*;

public record RegisterReq(
        @NotBlank
        @Pattern(
                regexp = "^[a-zA-Z\\s]+$",
                message = "Full name must not contain special characters"
        )
        String fullName,
        @Min(value = 0)
        @Size(min = 9 ,max = 11)
        @NotBlank
        String phone,
        String userName,
        @NotBlank
        String passWord,
        @NotBlank @Email
        String email
) {
}
