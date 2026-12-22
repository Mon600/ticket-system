package app.application.commands;

import app.domain.model.enums.Cause;

import java.util.UUID;

public record TicketCreationCommand(String title, Cause cause, UUID clientUuid, MessageCreationCommand message) {
}