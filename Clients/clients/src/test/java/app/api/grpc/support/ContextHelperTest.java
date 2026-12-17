package app.api.grpc.support;

import app.api.grpc.interceptor.utils.BearerExtractor;
import app.api.grpc.testutil.TestContexts;
import io.grpc.Context;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("ContextHelper: чтение значений из gRPC-контекста")
class ContextHelperTest {

    private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    @DisplayName("getUserIdFromContext возвращает UUID из контекста")
    void readsUserId() {
        Context ctx = Context.current()
                .withValue(BearerExtractor.USER_ID_CONTEXT_KEY, USER_ID.toString());
        Context previous = ctx.attach();
        try {
            assertThat(ContextHelper.getUserIdFromContext()).isEqualTo(USER_ID);
        } finally {
            ctx.detach(previous);
        }
    }

    @Test
    @DisplayName("getAccessTokenFromContext возвращает токен из контекста")
    void readsAccessToken() {
        TestContexts.runWithAccessToken("access-token-1",
                () -> assertThat(ContextHelper.getAccessTokenFromContext()).isEqualTo("access-token-1"));
    }

    @Test
    @DisplayName("getRoleFromContext возвращает роль из контекста")
    void readsRole() {
        TestContexts.runWith(USER_ID, "access-token-1", "ADMIN",
                () -> assertThat(ContextHelper.getRoleFromContext()).isEqualTo("ADMIN"));
    }

    @Test
    @DisplayName("без контекста userId -> NullPointerException (UUID.fromString(null))")
    void userIdWithoutContextThrows() {
        assertThrows(NullPointerException.class, ContextHelper::getUserIdFromContext);
    }

    @Test
    @DisplayName("без контекста accessToken -> null")
    void accessTokenWithoutContextIsNull() {
        assertThat(ContextHelper.getAccessTokenFromContext()).isNull();
    }

    @Test
    @DisplayName("битый UUID в контексте -> IllegalArgumentException")
    void malformedUserIdThrows() {
        Context ctx = Context.current()
                .withValue(BearerExtractor.USER_ID_CONTEXT_KEY, "not-a-uuid");
        Context previous = ctx.attach();
        try {
            assertThrows(IllegalArgumentException.class, ContextHelper::getUserIdFromContext);
        } finally {
            ctx.detach(previous);
        }
    }
}