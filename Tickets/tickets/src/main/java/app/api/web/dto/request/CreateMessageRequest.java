package app.api.web.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateMessageRequest(
        @NotNull
        UUID ticketUuid,

        @NotNull
        MessageRequest message) {
}