package app.api.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record EditMessageRequest(
        @NotBlank
        @Size(max = 1024)
        String text) { }