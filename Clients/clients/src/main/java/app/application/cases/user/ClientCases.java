package app.application.cases.user;

import app.application.cases.user.base.UserCases;
import app.application.cases.user.results.ClientResult;
import app.application.mapper.client.ClientCommandMapper;
import app.application.mapper.client.ClientResultMapper;
import app.domain.model.Client;
import app.domain.model.RefreshToken;
import app.domain.port.security.TokenProvider;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class ClientCases extends UserCases<Client, ClientResult> {
    public ClientCases(
            UserService<Client> service,
            ClientResultMapper resultMapper,
            ClientCommandMapper commandMapper,
            TokenProvider<RefreshToken> refreshTokenProvider
    ) {
        super(service, resultMapper, commandMapper, refreshTokenProvider);
    }
}