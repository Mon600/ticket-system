package app.api.grpc.support;

import app.api.grpc.interceptor.exception.InvalidTokenException;
import app.api.grpc.interceptor.utils.BearerExtractor;

import java.util.UUID;

public class ContextHelper {

    private ContextHelper() {}

    public static UUID getUserIdFromContext() {
        String userId = BearerExtractor.USER_ID_CONTEXT_KEY.get();
        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    public static String getAccessTokenFromContext() {
        String token = BearerExtractor.ACCESS_TOKEN_CONTEXT_KEY.get();
        try {
            return token;
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    public static String getRoleFromContext() {
        String role = BearerExtractor.ROLE_CONTEXT_KEY.get();
        try {
            return role;
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

}