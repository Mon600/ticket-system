package app.application.cases.token;

import app.application.cases.token.results.TokenPair;
import app.domain.model.AccessToken;
import app.domain.model.RefreshToken;
import app.domain.model.Role;
import app.domain.port.security.TokenProvider;
import app.domain.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenCases {
    private final AuthService authService;
    private final TokenProvider<AccessToken> accessTokenProvider;
    private final TokenProvider<RefreshToken> refreshTokenProvider;

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public boolean validateTokens(TokenPair tokens) {
        return authService.validateTokenPair(tokens.accessToken(), tokens.refreshToken());
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenPair refreshTokens(String refreshToken) {
        AccessToken token = authService.generateAccessByRefreshToken(refreshToken);
        return new TokenPair(token.getToken(), refreshToken);
    }

    @Transactional(rollbackFor = Exception.class)
    public void logout(TokenPair tokens) {
        authService.deleteTokens(tokens.accessToken(), tokens.refreshToken());
    }

    public TokenPair issueTokens(UUID userId, Role role) {
        AccessToken accessToken = accessTokenProvider.getToken(userId, role);
        RefreshToken refreshToken = refreshTokenProvider.getToken(userId, role);
        return new TokenPair(accessToken.getToken(), refreshToken.getToken());
    }
}