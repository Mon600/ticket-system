package app.application.cases.auth.base;

//import app.application.auth.commands.*;

import app.application.cases.auth.commands.ChangePasswordCommand;
import app.application.cases.auth.commands.LoginCommand;
import app.application.cases.auth.commands.ResetPasswordCommand;
import app.application.cases.auth.commands.ResetTokenCommand;
import app.application.cases.token.TokenCases;
import app.application.cases.token.results.TokenPair;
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
        if (command.newPassword().equals(command.oldPassword())) {
            throw new PasswordMatchesException("New password can't be the same as current one");
        }
        UUID userId = UUID.fromString(accessTokenProvider.getSubject(accessToken));
        T user = userService.changePassword(userId, command.oldPassword(), command.newPassword());
        refreshTokenProvider.revokeAll(user.getId());
        accessTokenProvider.revokeAll(user.getId());
        return tokenCases.issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public void getResetToken(ResetTokenCommand command) {
        String token = passwordResetTokenService.generateResetToken(command.email());
        emailSender.sendEmail(command.email(), "Password reset", token);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordCommand command) {
        T user = passwordResetTokenService.getUserByToken(command.resetToken());
        if (passwordHasher.validate(command.newPassword(), user.getHashedPassword())) {
            throw new PasswordMatchesException("old password and new one can't be the same");
        }
        passwordResetTokenService.resetPassword(user, command.newPassword());
        refreshTokenProvider.revokeAll(user.getId());
        accessTokenProvider.revokeAll(user.getId());
    }
}