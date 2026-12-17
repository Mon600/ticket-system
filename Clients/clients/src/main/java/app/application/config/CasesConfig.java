package app.application.config;

import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.token.TokenCases;
import app.application.cases.user.base.UserCases;
import app.application.cases.user.results.BaseUserResult;
import app.application.cases.user.results.ClientResult;
import app.application.mapper.base.UserCommandMapper;
import app.application.mapper.base.UserResultMapper;
import app.domain.model.AccessToken;
import app.domain.model.Client;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.PasswordResetTokenService;
import app.domain.service.base.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasesConfig {

    @Bean
    public UserCases<Client, ClientResult> clientCases(
            UserService<Client> userService,
            UserResultMapper<Client, ClientResult> userResultMapper,
            UserCommandMapper<Client> userCommandMapper,
            TokenProvider<RefreshToken> refreshTokenTokenProvider,
            TokenProvider<AccessToken> accessTokenTokenProvider) {
        return new UserCases<>(
                userService,
                userResultMapper,
                userCommandMapper,
                refreshTokenTokenProvider,
                accessTokenTokenProvider);
    }

    @Bean
    public UserCases<Employee, BaseUserResult> employeeCases(
            UserService<Employee> userService,
            UserResultMapper<Employee, BaseUserResult> userResultMapper,
            UserCommandMapper<Employee> userCommandMapper,
            TokenProvider<RefreshToken> refreshTokenTokenProvider,
            TokenProvider<AccessToken> accessTokenTokenProvider) {
        return new UserCases<>(
                userService,
                userResultMapper,
                userCommandMapper,
                refreshTokenTokenProvider,
                accessTokenTokenProvider);
    }

    @Bean
    public UserAuthCases<Client> clientAuthCases(
            UserService<Client> service,
            TokenProvider<AccessToken> accessTokenProvider,
            TokenProvider<RefreshToken> refreshTokenProvider,
            PasswordResetTokenService<Client> passwordResetService,
            PasswordHasher passwordHasher,
            EmailSender emailSender,
            Authenticator<Client> authenticator,
            TokenCases tokenCases) {
        return new UserAuthCases<>(
                service,
                accessTokenProvider,
                refreshTokenProvider,
                passwordResetService,
                passwordHasher,
                emailSender,
                authenticator,
                tokenCases);
    }

    @Bean
    public UserAuthCases<Employee> employeeUserAuthCases(
            UserService<Employee> service,
            TokenProvider<AccessToken> accessTokenProvider,
            TokenProvider<RefreshToken> refreshTokenProvider,
            PasswordResetTokenService<Employee> passwordResetService,
            PasswordHasher passwordHasher,
            EmailSender emailSender,
            Authenticator<Employee> authenticator,
            TokenCases tokenCases) {
        return new UserAuthCases<>(
                service,
                accessTokenProvider,
                refreshTokenProvider,
                passwordResetService,
                passwordHasher,
                emailSender,
                authenticator,
                tokenCases);
    }
}