package org.mycompany.something_service.dto.Event;

public record RegisteredEvent(
    Long userId,
    String email
) {}
