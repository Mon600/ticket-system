package app.application.cases.auth.base;

//import app.application.auth.commands.*;

import app.application.cases.auth.commands.ChangePasswordCommand;
import app.application.cases.auth.commands.LoginCommand;
import app.application.cases.auth.commands.ResetPasswordCommand;
import app.application.cases.auth.commands.ResetTokenCommand;
import app.application.cases.token.TokenCases;
import app.application.cases.token.results.TokenPair;
import app.domain.exceptions.InvalidDataException;
import app.domain.exceptions.NotFoundException;
import app.domain.exceptions.PasswordMatchesException;
import app.domain.model.AccessToken;
import app.domain.model.RefreshToken;
import app.domain.model.base.BaseUserModel;
import app.domain.port.notification.EmailSender;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.PasswordResetTokenService;
import app.domain.service.base.UserService;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 *
 * @param <T> - User domain type
 */
@AllArgsConstructor
public class UserAuthCases<T extends BaseUserModel> {
    private final UserService<T> userService;
    private final TokenProvider<AccessToken> accessTokenProvider;
    private final TokenProvider<RefreshToken> refreshTokenProvider;
    private final PasswordResetTokenService<T> passwordResetTokenService;
    private final PasswordHasher passwordHasher;
    private final EmailSender emailSender;
    private final Authenticator<T> authenticator;
    private final TokenCases tokenCases;


    @Transactional(rollbackFor = Exception.class)
    public TokenPair login(LoginCommand command) {
        T user = authenticator.authenticate(command.email(), command.password());
        return tokenCases.issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenPair changePassword(String accessToken, ChangePasswordCommand command) {
        UUID userId = accessTokenProvider.getSubject(accessToken);
        T user = userService.get(userId);
        if (!passwordHasher.validate(command.oldPassword(), user.getHashedPassword())) {
            throw new InvalidDataException("Wrong password");
        }
        ensurePasswordChanged(command.newPassword(), user.getHashedPassword());
        user = userService.changePassword(userId, command.newPassword());
        refreshTokenProvider.revokeAll(user.getId());
        accessTokenProvider.revokeAll(user.getId());
        return tokenCases.issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public void getResetToken(ResetTokenCommand command) {
        String token = passwordResetTokenService.generateResetToken(command.email());
        try {
            userService.getByEmail(command.email());
        } catch (NotFoundException e) {
            return;
        }
        emailSender.sendEmail(command.email(), "Password reset", token);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordCommand command) {
        T user = passwordResetTokenService.getUserByToken(command.resetToken());
        ensurePasswordChanged(command.newPassword(), user.getHashedPassword());
        if (!passwordResetTokenService.consumeToken(command.resetToken())) {
            throw new InvalidDataException("Invalid reset token");
        }
        passwordResetTokenService.resetPassword(user, command.newPassword());
        refreshTokenProvider.revokeAll(user.getId());
        accessTokenProvider.revokeAll(user.getId());
    }

    private void ensurePasswordChanged(String newPassword, String oldPasswordHash) {
        if (passwordHasher.validate(newPassword, oldPasswordHash)) {
            throw new PasswordMatchesException("old password and new one can't be the same");
        }
    }
}