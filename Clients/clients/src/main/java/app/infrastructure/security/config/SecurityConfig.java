package app.infrastructure.security.config;

import app.domain.model.Client;
import app.domain.model.Employee;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.service.base.UserService;
import app.infrastructure.security.adapter.AuthenticatorAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    public Authenticator<Client> clientAuthenticator(UserService<Client> userService, PasswordHasher passwordHasher) {
        return new AuthenticatorAdapter<>(
                userService,
                passwordHasher
        );
    }

    @Bean
    public Authenticator<Employee> employeeAuthenticator(UserService<Employee> userService, PasswordHasher passwordHasher) {
        return new AuthenticatorAdapter<>(
                userService,
                passwordHasher
        );
    }
}