package app.application.cases.auth;

import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.auth.commands.RegisterCommand;
import app.application.mapper.client.ClientCommandMapper;
import app.domain.model.AccessToken;
import app.domain.model.Client;
import app.domain.model.RefreshToken;
import app.domain.port.notification.EmailSender;
import app.domain.service.base.PasswordService;
import app.domain.service.base.RefreshTokenService;
import app.domain.service.base.TokenService;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class ClientAuthCases extends UserAuthCases<Client, RegisterCommand> {
    public ClientAuthCases(UserService<Client> service,
                           TokenService<AccessToken> accessTokenService,
                           RefreshTokenService<RefreshToken> refreshTokenService,
                           PasswordService<Client> passwordService,
                           EmailSender emailSender,
                           ClientCommandMapper commandMapper) {
        super(
                service,
                accessTokenService,
                refreshTokenService,
                passwordService,
                emailSender,
                commandMapper);
    }
}