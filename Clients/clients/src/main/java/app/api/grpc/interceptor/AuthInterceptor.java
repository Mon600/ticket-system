package app.api.grpc.interceptor;

import app.api.grpc.interceptor.exception.InvalidTokenException;
import app.api.grpc.interceptor.exception.NoAccessException;
import app.api.grpc.interceptor.exception.NoHeaderException;
import app.api.grpc.interceptor.utils.AccessPolicy;
import app.api.grpc.interceptor.utils.BearerExtractor;
import io.grpc.*;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

@Component
@GlobalServerInterceptor
@Order(1)
@Slf4j
@RequiredArgsConstructor
public class AuthInterceptor implements ServerInterceptor {
    private final BearerExtractor bearerExtractor;
    private final AccessPolicy accessPolicy;

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call,
                                                                 Metadata headers,
                                                                 ServerCallHandler<ReqT, RespT> next) {
    log.info(call.getMethodDescriptor().getFullMethodName());
    try {
        if (accessPolicy.isPublicMethod(call)) {
            return next.startCall(call, headers);
        }
        Context ctx = bearerExtractor.extractToken(headers);
        accessPolicy.CheckAccess(call, ctx);
        return Contexts.interceptCall(ctx, call, headers, next);
    } catch (NoHeaderException e) {
        return abortCall(call, Status.UNAUTHENTICATED, "No bearer headers");
    } catch (JwtException | IllegalArgumentException | NullPointerException | InvalidTokenException e) {
        return abortCall(call, Status.UNAUTHENTICATED, "Invalid token");
    } catch (NoAccessException e) {
        return abortCall(call, Status.PERMISSION_DENIED, "Forbidden");
    } catch (Exception e) {
        log.error(e.getMessage(), e);
        return abortCall(call, Status.INTERNAL, "Internal server error");
    }
    }

    public static <ReqT, RespT> ServerCall.Listener<ReqT> abortCall(ServerCall<ReqT, RespT> call,
                                                              Status status,
                                                              String description) {
        call.close(status.withDescription(description), new Metadata());
        return new ServerCall.Listener<>() {
        };
    }
}