package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record UserRoleReq(
        @NotNull
        @Positive
        Long userId,
        @NotNull
        @Positive
        Set<Long> roleId
) {
}
