package app.application.cases.auth;

import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.token.TokenCases;
import app.domain.model.AccessToken;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.PasswordResetTokenService;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeAuthCases extends UserAuthCases<Employee> {
    public EmployeeAuthCases(UserService<Employee> service,
                             TokenProvider<AccessToken> accessTokenProvider,
                             TokenProvider<RefreshToken> refreshTokenProvider,
                             PasswordResetTokenService<Employee> passwordResetService,
                             PasswordHasher passwordHasher,
                             EmailSender emailSender,
                             Authenticator<Employee> authenticator,
                             TokenCases tokenCases) {
        super(service,
                accessTokenProvider,
                refreshTokenProvider,
                passwordResetService,
                passwordHasher,
                emailSender,
                authenticator,
                tokenCases);
    }
}