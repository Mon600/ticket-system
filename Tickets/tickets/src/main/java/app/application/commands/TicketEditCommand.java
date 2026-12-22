package app.application.commands;

import app.domain.model.enums.Cause;

import java.util.UUID;

public record TicketEditCommand(UUID ticketUuid, String title, Cause cause, Boolean isClosed) {}