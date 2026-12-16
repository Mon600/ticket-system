package app.domain.service.base;

import app.domain.model.base.BaseUserModel;

public interface PasswordResetTokenService<T extends BaseUserModel> {

    String generateResetToken(String email);

    T getUserByToken(String token);

    void resetPassword(T user, String newPassword);
}