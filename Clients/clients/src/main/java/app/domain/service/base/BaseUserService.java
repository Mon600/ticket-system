package app.domain.service.base;

import app.domain.exceptions.InvalidDataException;
import app.domain.exceptions.NotFoundException;
import app.domain.model.base.BaseUserModel;
import app.domain.port.repository.base.BaseUserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 *  Base user service for base operations on users
 * @param <T> - User domain type
 */

public class BaseUserService <T extends BaseUserModel> implements UserService<T> {
    protected final PasswordService<T> passwordService;
    protected final BaseUserRepository<T> repository;
    private final String dummyHash;

    public BaseUserService(
            PasswordService<T> passwordService,
            BaseUserRepository<T> repository
    ) {
        this.passwordService = passwordService;
        this.repository = repository;
        this.dummyHash = passwordService.encode("dummy" + UUID.randomUUID());
    }

    @Override
    public T create(T user, String rawPassword) {
        String hashedPassword = passwordService.encode(rawPassword);
        user.setHashedPassword(hashedPassword);
        return repository.saveAndFlush(user);
    }

    @Override
    public T get(UUID id) {
        return repository.getById(id)
                .orElseThrow(() -> new NotFoundException("Not found."));
    }

    @Override
    public T getProtected(String email, String rawPassword) {
        Optional<T> userOpt = repository.getByEmail(email);

        String hashedPassword = userOpt
                .map(T::getHashedPassword)
                .orElse(dummyHash);

        if (passwordService.validate(rawPassword, hashedPassword) && userOpt.isPresent()) {
            return userOpt.get();
        } else {
            throw new InvalidDataException("Wrong password or email");
        }
    }

    @Override
    public T getByEmail(String email) {
        return repository.getByEmail(email)
                .orElseThrow(() -> new NotFoundException("Not found."));
    }

    @Override
    public T edit(UUID id, T user) {
        T existsUser = repository.getById(id)
                .orElseThrow(() -> new NotFoundException("Not found."));
        existsUser.setName(user.getName());
        existsUser.setSurname(user.getSurname());
        existsUser.setEmail(user.getEmail());
        existsUser.setPhoneNumber(user.getPhoneNumber());
        return repository.saveAndFlush(existsUser);
    }

    @Override
    public T changePassword(UUID id, String rawOldPassword, String rawNewPassword) {
        T existsUser = repository.getById(id)
                .orElseThrow(() -> new NotFoundException("Not found."));
        if (passwordService.validate(rawOldPassword, existsUser.getHashedPassword())) {
            existsUser.setHashedPassword(passwordService.encode(rawNewPassword));
            return repository.saveAndFlush(existsUser);
        } else {
            throw new InvalidDataException("Wrong password.");
        }
    }

    @Override
    public T delete(UUID id) {
        T existsUser = repository.getById(id)
                .orElseThrow(() -> new NotFoundException("Not found."));
        repository.delete(existsUser);
        return existsUser;
    }

    @Override
    public List<T> getAll() {
        return repository.getAll();
    }
}