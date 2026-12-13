package app.domain.port.security;

public interface PasswordGenerator {
    String generate(int length);
}