package app.application.cases.auth.base;

//import app.application.auth.commands.*;

import app.application.cases.auth.commands.*;
import app.application.cases.token.results.TokenPair;
import app.application.mapper.base.UserCommandMapper;
import app.domain.exceptions.PasswordMatchesException;
import app.domain.model.AccessToken;
import app.domain.model.RefreshToken;
import app.domain.model.Role;
import app.domain.model.base.BaseUserModel;
import app.domain.port.notification.EmailSender;
import app.domain.service.base.PasswordService;
import app.domain.service.base.RefreshTokenService;
import app.domain.service.base.TokenService;
import app.domain.service.base.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 *
 * @param <T> - User domain type
 */
@RequiredArgsConstructor
public class UserAuthCases<T extends BaseUserModel, R extends BaseRegisterCommand> {
    private final UserService<T> userService;
    private final TokenService<AccessToken> accessTokenService;
    private final RefreshTokenService<RefreshToken> refreshTokenService;
    private final PasswordService<T> passwordService;
    private final EmailSender emailSender;
    private final UserCommandMapper<T, R> userCommandMapper;

    @Transactional(rollbackFor = Exception.class)
    public TokenPair register(R command) {
        T user = userService.create(userCommandMapper
                .fromRegister(command), command.password());
        return issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenPair login(LoginCommand command) {
        T user = userService.getProtected(command.email(), command.password());
        return issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenPair changePassword(String accessToken, ChangePasswordCommand command) {
        if (command.newPassword().equals(command.oldPassword())) {
            throw new PasswordMatchesException("New password can't be the same as current one");
        }
        UUID userId = UUID.fromString(accessTokenService.getSubject(accessToken));
        T user = userService.changePassword(userId, command.oldPassword(), command.newPassword());
        refreshTokenService.revokeAll(user.getId());
        accessTokenService.revokeToken(accessToken);
        return issueTokens(user.getId(), user.getRole());
    }

    @Transactional(rollbackFor = Exception.class)
    public void getResetToken(ResetTokenCommand command) {
        String token = passwordService.generateResetToken(command.email());
        emailSender.sendEmail(command.email(), "Password reset", token);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordCommand command) {
        T user = passwordService.getUserByToken(command.resetToken());
        if (passwordService.validate(command.newPassword(), user.getHashedPassword())) {
            throw new PasswordMatchesException("old password and new one can't be the same");
        }
        passwordService.resetPassword(user, command.newPassword());
        refreshTokenService.revokeAll(user.getId());
    }


    private TokenPair issueTokens(UUID userId, Role role) {
        AccessToken accessToken = accessTokenService.generateToken(userId, role);
        RefreshToken refreshToken = refreshTokenService.generateToken(userId, role);
        return new TokenPair(accessToken.getToken(), refreshToken.getToken());
    }
}