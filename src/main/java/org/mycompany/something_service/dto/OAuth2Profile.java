package org.mycompany.something_service.dto;

import org.mycompany.something_service.enums.OAuth2Provider;

public record OAuth2Profile(
        OAuth2Provider provider,
        String providerUserId,
        String email,
        String name
) {
}
