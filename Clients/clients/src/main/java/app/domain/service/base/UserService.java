package app.domain.service.base;

import app.domain.model.base.BaseUserModel;

import java.util.List;
import java.util.UUID;


public interface UserService<T extends BaseUserModel> {

    T create(T user, String rawPassword);

    T get(UUID id);

    T getProtected(String email, String password);

    T getByEmail(String email);

    T edit(UUID id, T user);

    T changePassword(UUID id, String rawOldPassword, String rawNewPassword);

    T delete(UUID id);

    List<T> getAll();
}