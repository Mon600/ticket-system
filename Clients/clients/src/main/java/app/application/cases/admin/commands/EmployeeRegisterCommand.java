package app.application.cases.admin.commands;

import app.application.cases.auth.base.BaseRegisterCommand;
import app.domain.model.Role;

public record EmployeeRegisterCommand(
        String email,
        String name,
        String surname,
        String phone,
        Role role
) implements BaseRegisterCommand {
    @Override
    public String password() {
        return null;
    }
}