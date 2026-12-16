package app.infrastructure.security.adapter;

import app.domain.port.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class PasswordHasherAdapter implements PasswordHasher {
    private final PasswordEncoder encoder;

    @Override
    public Boolean validate(String rawPassword, String hashedPassword) {
        return encoder.matches(rawPassword, hashedPassword);
    }

    @Override
    public String hash(String password) {
        return encoder.encode(password);
    }
}