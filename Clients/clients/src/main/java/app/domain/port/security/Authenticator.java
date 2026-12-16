package app.domain.port.security;

import app.domain.model.base.BaseUserModel;

public interface Authenticator<T extends BaseUserModel> {
    T authenticate(String email, String rawPassword);
}