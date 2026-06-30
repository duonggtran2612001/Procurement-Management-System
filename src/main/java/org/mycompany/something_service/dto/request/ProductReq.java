package org.mycompany.something_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductReq(
        @NotBlank
        String name,
        String description,
        @NotNull
        BigDecimal price,
        String img_url,
        @NotBlank
        String status,
        @NotNull
        Long category_id
) {
}
