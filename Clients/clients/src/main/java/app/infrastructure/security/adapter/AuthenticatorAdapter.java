package app.infrastructure.security.adapter;

import app.domain.exceptions.InvalidDataException;
import app.domain.exceptions.NotFoundException;
import app.domain.model.base.BaseUserModel;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.service.base.UserService;


public class AuthenticatorAdapter<T extends BaseUserModel> implements Authenticator<T> {
    private final UserService<T> userService;
    private final PasswordHasher passwordHasher;
    private final String dummyHash;

    public AuthenticatorAdapter(UserService<T> userService, PasswordHasher passwordHasher) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
        this.dummyHash = passwordHasher.hash("dummy");
    }

    @Override
    public T authenticate(String email, String rawPassword) {
        try {
            T user = userService.getByEmail(email);
            if (!passwordHasher.validate(rawPassword, user.getHashedPassword())) {
                throw new InvalidDataException("Wrong email or password");
            }
            return user;
        } catch (NotFoundException e) {
            passwordHasher.validate(rawPassword, dummyHash);
            throw new InvalidDataException("Wrong email or password");
        }
    }
}