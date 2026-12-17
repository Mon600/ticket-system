package app.infrastructure.config;

import app.domain.model.AccessToken;
import app.domain.model.Client;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.port.storage.base.BaseStorageRepository;
import app.domain.port.repository.base.BaseUserRepository;
import app.domain.port.security.PasswordHasher;
import app.domain.port.security.TokenProvider;
import app.domain.service.auth.AuthService;
import app.domain.service.base.BasePasswordResetTokenService;
import app.domain.service.base.BaseUserService;
import app.domain.service.base.PasswordResetTokenService;
import app.domain.service.base.UserService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public AuthService authService(
            TokenProvider<RefreshToken> refreshTokenService,
            TokenProvider<AccessToken> accessTokenService) {
        return new AuthService(refreshTokenService, accessTokenService);
    }

    @Bean
    public PasswordResetTokenService<Client> clientPasswordResetTokenService(
            BaseUserRepository<Client> userRepository,
            @Qualifier("resetTokenRedisRepository") BaseStorageRepository<String> redisRepository,
            PasswordHasher passwordHasher

    ) {
        return new BasePasswordResetTokenService<>(
                userRepository,
                redisRepository,
                "CLIENT:",
                passwordHasher
        );
    }

    @Bean
    public PasswordResetTokenService<Employee> employeePasswordResetTokenService(
            BaseUserRepository<Employee> userRepository,
            @Qualifier("resetTokenRedisRepository") BaseStorageRepository<String> redisRepository,
            PasswordHasher passwordHasher

    ) {
        return new BasePasswordResetTokenService<>(
                userRepository,
                redisRepository,
                "EMPLOYEE:",
                passwordHasher
        );
    }

    @Bean
    public UserService<Client> clientService(
            PasswordHasher passwordHasher,
            BaseUserRepository<Client> repository) {
        return new BaseUserService<>(passwordHasher, repository);
    }


    @Bean
    public UserService<Employee> employeeService(
            PasswordHasher passwordHasher,
            BaseUserRepository<Employee> repository) {
        return new BaseUserService<>(passwordHasher, repository);
    }
}