package app.application.cases.auth;

import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.cases.auth.base.UserAuthCases;
import app.application.mapper.employee.EmployeeCommandMapper;
import app.domain.model.AccessToken;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.service.base.PasswordService;
import app.domain.service.base.RefreshTokenService;
import app.domain.service.base.TokenService;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeAuthCases extends UserAuthCases<Employee, EmployeeRegisterCommand> {
    public EmployeeAuthCases(UserService<Employee> service,
                             TokenService<AccessToken> accessTokenService,
                             RefreshTokenService<RefreshToken> refreshTokenService,
                             PasswordService<Employee> passwordService,
                             EmailSender emailSender,
                             EmployeeCommandMapper commandMapper) {
        super(
                service,
                accessTokenService,
                refreshTokenService,
                passwordService,
                emailSender,
                commandMapper);
    }
}