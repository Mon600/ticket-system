package app.api.grpc.interceptor.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "grpc")
public class RateLimitProperties {
    private Set<String> limitedMethods = Set.of();
}