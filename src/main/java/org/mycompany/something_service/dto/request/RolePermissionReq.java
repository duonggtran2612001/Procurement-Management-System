package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RolePermissionReq(
        @NotNull
        @Positive
        Long roleId,
        @NotNull
        @Positive
        Long permissionId
) {
}
