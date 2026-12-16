package app.application.cases.auth.commands;

public record RegisterCommand (
        String name,
        String surname,
        String email,
        String phone,
        String password) {}