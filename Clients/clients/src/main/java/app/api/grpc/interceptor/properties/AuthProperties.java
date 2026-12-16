package app.api.grpc.interceptor.properties;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@ConfigurationProperties(prefix = "grpc.auth")
@Getter
@Setter
public class AuthProperties {

    private Set<String> publicMethods = Set.of();

    private List<MethodRule> employeesOnlyMethods = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    private final Map<String, Set<String>> methodRoles = new HashMap<>();

    @PostConstruct
    public void init() {
        for (MethodRule rule : employeesOnlyMethods) {
            for (String method : rule.getMethods()) {
                methodRoles
                        .computeIfAbsent(method.trim(), k -> new HashSet<>())
                        .addAll(rule.getRoles());
            }
        }
    }

    public Set<String> getAllowedRoles(String fullMethodName) {
        return methodRoles.getOrDefault(fullMethodName, Set.of());
    }

    public boolean isEmployeeOnly(String fullMethodName) {
        return methodRoles.containsKey(fullMethodName);
    }

    public boolean isPublic(String fullMethodName) {
        return publicMethods.contains(fullMethodName);
    }

    @Getter
    @Setter
    public static class MethodRule {
        private List<String> methods = new ArrayList<>();
        private Set<String> roles = new HashSet<>();
    }
}