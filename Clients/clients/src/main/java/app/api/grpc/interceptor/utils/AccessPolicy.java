package app.api.grpc.interceptor.utils;

import app.api.grpc.interceptor.exception.NoAccessException;
import app.api.grpc.interceptor.properties.AuthProperties;
import io.grpc.Context;
import io.grpc.ServerCall;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class AccessPolicy {
    private final AuthProperties authProperties;



    public <ReqT, RespT> boolean isPublicMethod(ServerCall<ReqT, RespT> call) {
        String fullMethodName = call.getMethodDescriptor().getFullMethodName();
        return authProperties.isPublic(fullMethodName);
    }

    public <ReqT, RespT> boolean isEmployeeOnlyMethod(ServerCall<ReqT, RespT> call) {
        String fullMethodName = call.getMethodDescriptor().getFullMethodName();
        return authProperties.isEmployeeOnly(fullMethodName);
    }

    public <ReqT, RespT> void CheckAccess(ServerCall<ReqT, RespT> call, Context ctx) {
        String fullMethodName = call.getMethodDescriptor().getFullMethodName();
        if (isPublicMethod(call)) {
            return;
        }
        if (!isEmployeeOnlyMethod(call)) {
            return;
        }
        Set<String> allowedRoles = authProperties.getAllowedRoles(fullMethodName);
        String role = BearerExtractor.ROLE_CONTEXT_KEY.get(ctx);
        if (role == null || !allowedRoles.contains(role)) {
            throw new NoAccessException("Forbidden");
        }
    }
}