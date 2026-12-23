package app.api.web.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        String title,
        String cause,
        UUID clientUuid,
        UUID employeeUuid,
        Boolean isClosed,
        Instant createdAt,
        Instant updatedAt
) {
}