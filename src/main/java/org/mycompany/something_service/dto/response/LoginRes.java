package org.mycompany.something_service.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;


@Builder
public record LoginRes(
        String accessToken,
        String refreshToken,
        LocalDateTime expireTime
) {
}
