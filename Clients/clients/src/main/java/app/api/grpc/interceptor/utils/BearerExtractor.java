package app.api.grpc.interceptor.utils;

import app.api.grpc.interceptor.exception.InvalidTokenException;
import app.api.grpc.interceptor.exception.NoHeaderException;
import app.domain.model.AccessToken;
import app.domain.port.security.TokenProvider;
import io.grpc.Context;
import io.grpc.Metadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BearerExtractor {
    public static final Context.Key<String> USER_ID_CONTEXT_KEY = Context.key("userId");
    public static final Context.Key<String> ACCESS_TOKEN_CONTEXT_KEY = Context.key("accessToken");
    public static final Context.Key<String> ROLE_CONTEXT_KEY = Context.key("role");
    private static final Metadata.Key<String> AUTHORIZATION_METADATA_KEY = Metadata.Key.of("authorization",
            Metadata.ASCII_STRING_MARSHALLER);
    private final TokenProvider<AccessToken> tokenProvider;


    public Context extractToken(Metadata headers) {
        String authorization = headers.get(AUTHORIZATION_METADATA_KEY);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new NoHeaderException("No authorization headers or token");
        }
        String token = authorization.substring("Bearer ".length() );
        if (token.isBlank()) {
            throw new NoHeaderException("No authorization headers or token");
        }
        if (!tokenProvider.validateToken(token)) {
            throw new InvalidTokenException("Invalid token");
        }

        UUID userId = tokenProvider.getSubject(token);
        String role = tokenProvider.getRole(token).toString();

        return Context.current()
                .withValue(USER_ID_CONTEXT_KEY, userId.toString())
                .withValue(ACCESS_TOKEN_CONTEXT_KEY, token)
                .withValue(ROLE_CONTEXT_KEY, role);
    }
}