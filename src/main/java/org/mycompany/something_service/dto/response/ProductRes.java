package org.mycompany.something_service.dto.response;

import org.mycompany.something_service.entity.Category;

import java.math.BigDecimal;

public record ProductRes(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String status,
        String category
) {
}
