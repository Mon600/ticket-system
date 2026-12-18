package app.api.grpc.interceptor.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Set;

@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitProperties {

    private boolean trustProxy = false;
    private Set<String> trustedProxies = Set.of("127.0.0.1", "0:0:0:0:0:0:0:1");

    private LimitConfig defaultLimit = new LimitConfig(10, 10, Duration.ofMinutes(1));
    private LimitConfig heavyLimit = new LimitConfig(5, 5, Duration.ofMinutes(1));
    private HeavyMethods heavyMethods = new HeavyMethods();

    private Set<String> excludedMethods = Set.of(
            "grpc.health.v1.Health/Check",
            "grpc.health.v1.Health/Watch"
    );

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LimitConfig {
        private int capacity;
        private int refillTokens;
        private Duration refillPeriod;
    }

    @Data
    public static class HeavyMethods {
        private Set<String> methods = Set.of();
    }
}