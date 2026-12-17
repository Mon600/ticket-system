package app.api.grpc.interceptor.utils;

import app.api.grpc.interceptor.exception.InvalidTokenException;
import app.api.grpc.interceptor.exception.NoHeaderException;
import app.domain.model.AccessToken;
import app.domain.model.Role;
import app.domain.port.security.TokenProvider;
import io.grpc.Context;
import io.grpc.Metadata;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.UUID;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("BearerExtractor: извлечение и проверка Bearer-токена из заголовков")
class BearerExtractorTest {

    private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);
    private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Mock
    private TokenProvider<AccessToken> tokenProvider;

    private BearerExtractor extractor;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        extractor = new BearerExtractor(tokenProvider);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    private Metadata headersWith(String value) {
        Metadata headers = new Metadata();
        if (value != null) {
            headers.put(AUTHORIZATION, value);
        }
        return headers;
    }

    @Test
    @DisplayName("нет заголовка authorization -> NoHeaderException")
    void throwsWhenHeaderMissing() {
        assertThrows(NoHeaderException.class, () -> extractor.extractToken(new Metadata()));
        verifyNoInteractions(tokenProvider);
    }

    @Test
    @DisplayName("схема не Bearer -> NoHeaderException")
    void throwsWhenSchemeIsNotBearer() {
        assertThrows(NoHeaderException.class,
                () -> extractor.extractToken(headersWith("Basic dXNlcjpwYXNz")));
        verifyNoInteractions(tokenProvider);
    }

    @Test
    @DisplayName("пустой токен после 'Bearer ' -> NoHeaderException")
    void throwsWhenTokenIsBlank() {
        assertThrows(NoHeaderException.class,
                () -> extractor.extractToken(headersWith("Bearer    ")));
        verifyNoInteractions(tokenProvider);
    }

    @Test
    @DisplayName("невалидный токен -> InvalidTokenException")
    void throwsWhenTokenInvalid() {
        when(tokenProvider.validateToken("bad-token")).thenReturn(false);

        assertThrows(InvalidTokenException.class,
                () -> extractor.extractToken(headersWith("Bearer bad-token")));

        verify(tokenProvider).validateToken("bad-token");
    }

    @Test
    @DisplayName("валидный токен -> контекст с userId, accessToken и role")
    void fillsContextForValidToken() {
        when(tokenProvider.validateToken("good-token")).thenReturn(true);
        when(tokenProvider.getSubject("good-token")).thenReturn(USER_ID);
        when(tokenProvider.getRole("good-token")).thenReturn(Role.ADMIN);

        Context ctx = extractor.extractToken(headersWith("Bearer good-token"));

        assertThat(BearerExtractor.USER_ID_CONTEXT_KEY.get(ctx)).isEqualTo(USER_ID.toString());
        assertThat(BearerExtractor.ACCESS_TOKEN_CONTEXT_KEY.get(ctx)).isEqualTo("good-token");
        assertThat(BearerExtractor.ROLE_CONTEXT_KEY.get(ctx)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("префикс 'Bearer ' отрезается: провайдер получает чистый токен")
    void stripsBearerPrefix() {
        when(tokenProvider.validateToken("pure-token")).thenReturn(true);
        when(tokenProvider.getSubject("pure-token")).thenReturn(USER_ID);
        when(tokenProvider.getRole("pure-token")).thenReturn(Role.CLIENT);

        extractor.extractToken(headersWith("Bearer pure-token"));

        verify(tokenProvider).validateToken("pure-token");
        verify(tokenProvider).getSubject("pure-token");
        verify(tokenProvider).getRole("pure-token");
    }
}