package app.application.cases.admin;

import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.cases.user.results.BaseUserResult;
import app.application.cases.user.results.ClientResult;
import app.application.mapper.base.UserCommandMapper;
import app.application.mapper.client.ClientResultMapper;
import app.application.mapper.employee.EmployeeResultMapper;
import app.domain.model.Client;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.security.PasswordGenerator;
import app.domain.service.base.RefreshTokenService;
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
    private final UserCommandMapper<Employee, EmployeeRegisterCommand> commandMapper;
    private final EmployeeResultMapper employeeResultMapper;
    private final ClientResultMapper clientResultMapper;
    private final RefreshTokenService<RefreshToken> refreshTokenService;

    @Transactional(rollbackFor = Exception.class)
    public BaseUserResult register(EmployeeRegisterCommand command) {
        String password = passwordGenerator.generate(BASE_PASSWORD_LENGTH);
        Employee employee = commandMapper.fromRegister(command);
        return employeeResultMapper.toResult(employeeUserService.create(employee, password));
    }

    @Transactional(rollbackFor = Exception.class)
    public BaseUserResult delete(UUID uuid) {
        BaseUserResult deletedEmployee = employeeResultMapper.toResult(employeeUserService.delete(uuid));
        refreshTokenService.revokeAll(uuid);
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