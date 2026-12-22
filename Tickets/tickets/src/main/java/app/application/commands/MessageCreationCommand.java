package app.application.commands;

import java.util.UUID;

public record MessageCreationCommand(UUID userUuid, String userRole, String text) {
}