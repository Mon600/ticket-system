package app.domain.service.base;

import app.domain.exceptions.NotFoundException;
import app.domain.model.base.BaseUserModel;
import app.domain.port.repository.base.BaseUserRepository;
import app.domain.port.security.PasswordHasher;

import java.util.List;
import java.util.UUID;

/**
 *  Base user service for base operations on users
 * @param <T> - User domain type
 */

public class BaseUserService <T extends BaseUserModel> implements UserService<T> {
    protected final PasswordHasher passwordHasher;
    protected final BaseUserRepository<T> repository;


    public BaseUserService(
            PasswordHasher passwordHasher,
            BaseUserRepository<T> repository
    ) {
        this.passwordHasher = passwordHasher;
        this.repository = repository;
    }

    @Override
    public T create(T user, String rawPassword) {
        String hashedPassword = passwordHasher.hash(rawPassword);
        user.setHashedPassword(hashedPassword);
        return repository.saveAndFlush(user);
    }

    @Override
    public T get(UUID id) {
        return getOrThrow(id);
    }

    @Override
    public T getByEmail(String email) {
        return repository.getByEmail(email)
                .orElseThrow(() -> new NotFoundException("Not found."));
    }

    @Override
    public T edit(UUID id, T user) {
        T existsUser = getOrThrow(id);
        existsUser.setName(user.getName());
        existsUser.setSurname(user.getSurname());
        existsUser.setEmail(user.getEmail());
        existsUser.setPhoneNumber(user.getPhoneNumber());
        return repository.saveAndFlush(existsUser);
    }

    @Override
    public T changePassword(UUID id, String rawNewPassword) {
        T existsUser = getOrThrow(id);
        existsUser.setHashedPassword(passwordHasher.hash(rawNewPassword));
        return repository.saveAndFlush(existsUser);
    }

    @Override
    public T delete(UUID id) {
        T existsUser = getOrThrow(id);
        repository.delete(existsUser);
        return existsUser;
    }

    @Override
    public List<T> getAll() {
        return repository.getAll();
    }

    private T getOrThrow(UUID id) {
        return repository.getById(id)
                .orElseThrow(() -> new NotFoundException("Not found."));
    }
}