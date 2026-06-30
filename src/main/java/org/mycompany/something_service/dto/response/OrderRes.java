package org.mycompany.something_service.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderRes(
        UUID orderId,
        String orderNo,
        UUID userId,
        LocalDateTime orderDate,
        String status,
        String Type,
        String orderAddress
) {
}
