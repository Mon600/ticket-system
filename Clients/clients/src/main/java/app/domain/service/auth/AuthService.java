package app.domain.service.auth;

import app.domain.exceptions.InvalidDataException;
import app.domain.model.AccessToken;
import app.domain.model.RefreshToken;
import app.domain.port.security.TokenProvider;
import lombok.AllArgsConstructor;

import java.util.UUID;


@AllArgsConstructor
public class AuthService {
    private final TokenProvider<RefreshToken> refreshTokenProvider;
    private final TokenProvider<AccessToken> accessTokenProvider;

    public boolean validateTokenPair(String accessToken, String refreshToken) {
        if (accessTokenProvider.validateToken(accessToken) && refreshTokenProvider.validateToken(refreshToken)) {
            UUID accessSubject = accessTokenProvider.getSubject(accessToken);
            UUID refreshSubject = refreshTokenProvider.getSubject(refreshToken);
            return accessSubject.equals(refreshSubject);
        }
        return false;
    }

    public AccessToken generateAccessByRefreshToken(String refreshToken) {
        RefreshToken token = refreshTokenProvider.validateAndGetToken(refreshToken);
        if (token == null) {
            throw new InvalidDataException("Invalid token");
        }
        return accessTokenProvider.getToken(
                token.getSubject(),
                token.getRole()
        );
    }

    public void deleteTokens(String accessToken, String refreshToken) {
        accessTokenProvider.revokeToken(accessToken);
        refreshTokenProvider.revokeToken(refreshToken);
    }
}