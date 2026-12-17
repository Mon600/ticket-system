package app.application.cases.admin;

import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.cases.user.results.BaseUserResult;
import app.application.cases.user.results.ClientResult;
import app.application.mapper.base.RegisterCommandMapper;
import app.application.mapper.client.ClientResultMapper;
import app.application.mapper.employee.EmployeeResultMapper;
import app.domain.model.AccessToken;
import app.domain.model.Client;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.port.security.PasswordGenerator;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminCases {
    private static final int BASE_PASSWORD_LENGTH = 16;
    private final UserService<Employee> employeeUserService;
    private final UserService<Client> clientUserService;
    private final PasswordGenerator passwordGenerator;
    private final EmployeeResultMapper employeeResultMapper;
    private final ClientResultMapper clientResultMapper;
    private final TokenProvider<RefreshToken> refreshTokenProvider;
    private final TokenProvider<AccessToken> accessTokenTokenProvider;
    private final EmailSender emailSender;
    private final RegisterCommandMapper<Employee, EmployeeRegisterCommand> commandMapper;

    @Transactional(rollbackFor = Exception.class)
    public BaseUserResult register(EmployeeRegisterCommand command) {
        String password = passwordGenerator.generate(BASE_PASSWORD_LENGTH);
        Employee employee = commandMapper.fromRegister(command);
        Employee registeredEmployee = employeeUserService.create(employee, password);
        emailSender.sendEmail(
                registeredEmployee.getEmail(),
                "Добро пожаловать в команду!",
                "Данные от вашего аккаунта сотрудника:\n" +
                        "почта: " + registeredEmployee.getEmail() +
                        "\nпароль: " + password);
        return employeeResultMapper.toResult(registeredEmployee);
    }

    @Transactional(rollbackFor = Exception.class)
    public BaseUserResult delete(UUID uuid) {
        BaseUserResult deletedEmployee = employeeResultMapper.toResult(employeeUserService.delete(uuid));
        refreshTokenProvider.revokeAll(uuid);
        accessTokenTokenProvider.revokeAll(uuid);
        return deletedEmployee;
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public List<BaseUserResult> getAllEmployees() {
        return employeeUserService.getAll().stream().map(employeeResultMapper::toResult).toList();
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public List<ClientResult> getAllClients() {
        return clientUserService.getAll().stream().map(clientResultMapper::toResult).toList();
    }
}