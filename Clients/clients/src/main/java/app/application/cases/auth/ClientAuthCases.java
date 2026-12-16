package app.application.cases.auth;

import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.token.TokenCases;
import app.domain.model.AccessToken;
import app.domain.model.Client;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.port.security.Authenticator;
import app.domain.port.security.PasswordHasher;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.PasswordResetTokenService;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class ClientAuthCases extends UserAuthCases<Client> {

    public ClientAuthCases(UserService<Client> service,
                           TokenProvider<AccessToken> accessTokenProvider,
                           TokenProvider<RefreshToken> refreshTokenProvider,
                           PasswordResetTokenService<Client> passwordResetService,
                           PasswordHasher passwordHasher,
                           EmailSender emailSender,
                           Authenticator<Client> authenticator,
                           TokenCases tokenCases,
                           ClientRegistrationCase clientRegistrationCase) {
        super(service,
                accessTokenProvider,
                refreshTokenProvider,
                passwordResetService,
                passwordHasher,
                emailSender,
                authenticator,
                tokenCases);
    }
}