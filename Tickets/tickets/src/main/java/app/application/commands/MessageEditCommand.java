package app.application.commands;

import java.util.UUID;

public record MessageEditCommand (UUID messageUuid, String text){
}