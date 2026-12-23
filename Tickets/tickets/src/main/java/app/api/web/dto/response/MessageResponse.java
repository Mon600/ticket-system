package app.api.web.dto.response;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        String text,
        UUID userUuid,
        String userRole,
        UUID ticketUuid,
        Instant createdAt,
        Instant updatedAt) {
}