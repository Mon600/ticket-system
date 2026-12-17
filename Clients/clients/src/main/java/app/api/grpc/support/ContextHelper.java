package app.api.grpc.support;

import app.api.grpc.interceptor.utils.BearerExtractor;

import java.util.UUID;

public class ContextHelper {

    private ContextHelper() {}

    public static UUID getUserIdFromContext() {
        String userId = BearerExtractor.USER_ID_CONTEXT_KEY.get();
        return UUID.fromString(userId);
    }

    public static String getAccessTokenFromContext() {
        return BearerExtractor.ACCESS_TOKEN_CONTEXT_KEY.get();
    }

    public static String getRoleFromContext() {
        return BearerExtractor.ROLE_CONTEXT_KEY.get();
    }

}