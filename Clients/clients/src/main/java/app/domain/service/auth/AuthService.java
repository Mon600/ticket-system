package app.domain.service.auth;

import app.domain.exceptions.InvalidDataException;
import app.domain.model.AccessToken;
import app.domain.model.RefreshToken;
import app.domain.port.security.TokenProvider;
import lombok.AllArgsConstructor;


@AllArgsConstructor
public class AuthService {
    private final TokenProvider<RefreshToken> refreshTokenProvider;
    private final TokenProvider<AccessToken> accessTokenProvider;

    public boolean validateTokenPair(String accessToken, String refreshToken) {
        String accessSubject = accessTokenProvider.getSubject(accessToken);
        String refreshSubject = refreshTokenProvider.getSubject(refreshToken);
        if (!accessSubject.equals(refreshSubject)) {
            return false;
        }
        return accessTokenProvider.validateToken(accessToken) && refreshTokenProvider.validateToken(refreshToken);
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