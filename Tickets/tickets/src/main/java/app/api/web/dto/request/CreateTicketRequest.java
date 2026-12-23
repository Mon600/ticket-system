package app.api.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank
        @Size(max = 128)
        String title,

        @NotBlank
        @Size(max = 32)
        String cause,

        @NotNull
        MessageRequest message
) {
}