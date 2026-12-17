package app.domain.service.base;

import app.domain.model.base.BaseUserModel;

public interface PasswordResetTokenService<T extends BaseUserModel> {

    String generateResetToken(String email);

    T getUserByToken(String token);

    boolean consumeToken(String token);

    void resetPassword(T user, String newPassword);
}