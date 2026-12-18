package app.api.grpc.interceptor;

import app.api.grpc.interceptor.properties.RateLimitProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.grpc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@GlobalServerInterceptor
@Order(0)
@RequiredArgsConstructor
public class IpRateLimitInterceptor implements ServerInterceptor {

    private final RateLimitProperties properties;

    private static final Metadata.Key<String> X_FORWARDED_FOR =
            Metadata.Key.of("x-forwarded-for", Metadata.ASCII_STRING_MARSHALLER);
    private static final Metadata.Key<String> RETRY_AFTER =
            Metadata.Key.of("retry-after", Metadata.ASCII_STRING_MARSHALLER);

    private record BucketKey(String ip, String method) {}

    private final Cache<BucketKey, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(100_000)
            .build();

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        String fullMethodName = call.getMethodDescriptor().getFullMethodName();

        if (properties.getExcludedMethods().contains(fullMethodName)) {
            return next.startCall(call, headers);
        }

        String clientIp = extractClientIp(call, headers);
        if (clientIp == null) {
            log.warn("Could not resolve client IP for method {}", fullMethodName);
            return next.startCall(call, headers);
        }

        RateLimitProperties.LimitConfig limitConfig = resolveLimitConfig(fullMethodName);
        BucketKey key = new BucketKey(clientIp, fullMethodName);
        Bucket bucket = buckets.get(key, k -> createBucket(limitConfig));

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            return next.startCall(call, headers);
        }

        long waitSeconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
        log.warn("Rate limit exceeded: ip={}, method={}, retryAfter={}s", clientIp, fullMethodName, waitSeconds);

        Metadata trailers = new Metadata();
        trailers.put(RETRY_AFTER, String.valueOf(waitSeconds));

        call.close(
                Status.RESOURCE_EXHAUSTED.withDescription("Too many requests. Retry after " + waitSeconds + "s"),
                trailers
        );
        return new ServerCall.Listener<>() {};
    }

    private RateLimitProperties.LimitConfig resolveLimitConfig(String fullMethodName) {
        Set<String> heavyMethods = properties.getHeavyMethods().getMethods();
        boolean isHeavy = heavyMethods.contains(fullMethodName);

        return isHeavy ? properties.getHeavyLimit() : properties.getDefaultLimit();
    }

    private Bucket createBucket(RateLimitProperties.LimitConfig config) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(config.getCapacity())
                .refillIntervally(config.getRefillTokens(), config.getRefillPeriod())
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String extractClientIp(ServerCall<?, ?> call, Metadata headers) {
        SocketAddress remoteAddr = call.getAttributes().get(Grpc.TRANSPORT_ATTR_REMOTE_ADDR);
        String directIp = (remoteAddr instanceof InetSocketAddress inet)
                ? inet.getAddress().getHostAddress()
                : null;

        if (properties.isTrustProxy() && isTrustedProxy(directIp)) {
            String forwarded = headers.get(X_FORWARDED_FOR);
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return directIp;
    }

    private boolean isTrustedProxy(String ip) {
        if (ip == null) return false;
        return properties.getTrustedProxies().isEmpty() || properties.getTrustedProxies().contains(ip);
    }
}