package app.application.cases.auth;

import app.application.cases.auth.commands.RegisterCommand;
import app.application.cases.token.TokenCases;
import app.application.cases.token.results.TokenPair;
import app.application.mapper.base.RegisterCommandMapper;
import app.domain.model.Client;
import app.domain.service.base.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientRegistrationCase {
    private final UserService<Client> clientService;
    private final TokenCases tokenCases;
    private final RegisterCommandMapper<Client, RegisterCommand> commandMapper;


    @Transactional(rollbackFor = Exception.class)
    public TokenPair register(RegisterCommand command) {
        Client client = clientService.create(commandMapper.fromRegister(command), command.password());
        return tokenCases.issueTokens(client.getId(), client.getRole());
    }
}