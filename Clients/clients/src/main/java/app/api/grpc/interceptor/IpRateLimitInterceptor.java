package app.api.grpc.interceptor;

import app.api.grpc.interceptor.properties.RateLimitProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.grpc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.Duration;

@Slf4j
@Component
@GlobalServerInterceptor
@Order(0)
@RequiredArgsConstructor
public class IpRateLimitInterceptor implements ServerInterceptor {
    private final RateLimitProperties rateLimitProperties;

    private static final Metadata.Key<String> X_FORWARDED_FOR =
            Metadata.Key.of("x-forwarded-for", Metadata.ASCII_STRING_MARSHALLER);

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(100_000)
            .build();

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {
        String methodName = call.getMethodDescriptor().getFullMethodName();
        if (!rateLimitProperties.getLimitedMethods().contains(methodName)) {
            return next.startCall(call, headers);
        }
        String clientIp = extractClientIp(call, headers);
        Bucket bucket = buckets.get(clientIp, this::createNewBucket);

        if (bucket.tryConsume(1)) {
            return next.startCall(call, headers);
        }

        call.close(
                Status.RESOURCE_EXHAUSTED.withDescription("Too many requests"),
                new Metadata()
        );
        return new ServerCall.Listener<>() {};
    }

    private Bucket createNewBucket(String ip) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(5)
                .refillGreedy(5, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String extractClientIp(ServerCall<?, ?> call, Metadata headers) {
        String forwarded = headers.get(X_FORWARDED_FOR);
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }

        SocketAddress remoteAddr = call.getAttributes().get(Grpc.TRANSPORT_ATTR_REMOTE_ADDR);
        if (remoteAddr instanceof InetSocketAddress inetSocketAddress) {
            return inetSocketAddress.getAddress().getHostAddress();
        }
        return "unknown";
    }
}