package app.application.cases.auth.commands;

import app.application.cases.auth.base.BaseRegisterCommand;

public record RegisterCommand (
        String name,
        String surname,
        String email,
        String phone,
        String password) implements BaseRegisterCommand {}