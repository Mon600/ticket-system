package app.api.grpc.testutil;

import app.api.grpc.interceptor.utils.BearerExtractor;
import io.grpc.Context;

import java.util.UUID;

/**
 * Хелперы для запуска кода внутри gRPC Context с значениями,
 * которые в проде кладёт туда BearerExtractor / AuthInterceptor.
 */
public final class TestContexts {

    private TestContexts() {
    }

    /** Выполнить действие с userId в контексте (для getMe / edit / delete). */
    public static void runWithUserId(UUID userId, Runnable action) {
        runIn(Context.current().withValue(
                BearerExtractor.USER_ID_CONTEXT_KEY, userId.toString()), action);
    }

    /** Выполнить действие с access-токеном в контексте (для changePassword / logout / validateToken). */
    public static void runWithAccessToken(String accessToken, Runnable action) {
        runIn(Context.current().withValue(
                BearerExtractor.ACCESS_TOKEN_CONTEXT_KEY, accessToken), action);
    }

    /** Выполнить действие с полным набором значений (userId, accessToken, role). */
    public static void runWith(UUID userId, String accessToken, String role, Runnable action) {
        Context ctx = Context.current()
                .withValue(BearerExtractor.USER_ID_CONTEXT_KEY, userId == null ? null : userId.toString())
                .withValue(BearerExtractor.ACCESS_TOKEN_CONTEXT_KEY, accessToken)
                .withValue(BearerExtractor.ROLE_CONTEXT_KEY, role);
        runIn(ctx, action);
    }

    private static void runIn(Context ctx, Runnable action) {
        Context previous = ctx.attach();
        try {
            action.run();
        } finally {
            ctx.detach(previous);
        }
    }
}
