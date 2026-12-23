package app.api.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UserData(
        @NotNull
        UUID userId,

        @NotNull
        String userRole) {
}