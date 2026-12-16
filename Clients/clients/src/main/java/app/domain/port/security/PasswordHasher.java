package app.domain.port.security;

public interface PasswordHasher {
    Boolean validate(String rawPassword, String hashedPassword);

    String hash(String password);
}