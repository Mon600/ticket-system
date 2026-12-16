package app.application.cases.admin.commands;

import app.domain.model.Role;

public record EmployeeRegisterCommand(
        String email,
        String name,
        String surname,
        String phone,
        Role role
) {

}