package app.api.grpc.interceptor.utils;

import app.api.grpc.interceptor.exception.NoAccessException;
import app.api.grpc.interceptor.properties.AuthProperties;
import app.api.grpc.testutil.GrpcTestCalls;
import io.grpc.Context;
import io.grpc.ServerCall;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("AccessPolicy: публичные методы и ролевой доступ")
class AccessPolicyTest {

    private static final String PUBLIC_METHOD = "ClientAuthService/Login";
    private static final String EMPLOYEE_METHOD = "ClientService/GetById";
    private static final String ADMIN_METHOD = "AdminService/RegisterEmployee";
    private static final String ANY_AUTHENTICATED_METHOD = "ClientService/GetMe";

    private AccessPolicy policy;

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties();
        properties.setPublicMethods(Set.of(PUBLIC_METHOD));

        AuthProperties.MethodRule employeeRule = new AuthProperties.MethodRule();
        employeeRule.setMethods(List.of(EMPLOYEE_METHOD));
        employeeRule.setRoles(Set.of("EMPLOYEE", "ADMIN"));

        AuthProperties.MethodRule adminRule = new AuthProperties.MethodRule();
        adminRule.setMethods(List.of(ADMIN_METHOD));
        adminRule.setRoles(Set.of("ADMIN"));

        properties.setEmployeesOnlyMethods(List.of(employeeRule, adminRule));
        properties.init();

        policy = new AccessPolicy(properties);
    }

    private Context contextWithRole(String role) {
        return Context.current().withValue(BearerExtractor.ROLE_CONTEXT_KEY, role);
    }

    @Test
    @DisplayName("публичный метод определяется по полному имени")
    void detectsPublicMethod() {
        assertThat(policy.isPublicMethod(GrpcTestCalls.unaryCall(PUBLIC_METHOD))).isTrue();
        assertThat(policy.isPublicMethod(GrpcTestCalls.unaryCall(EMPLOYEE_METHOD))).isFalse();
    }

    @Test
    @DisplayName("employee-only метод определяется по полному имени")
    void detectsEmployeeOnlyMethod() {
        assertThat(policy.isEmployeeOnlyMethod(GrpcTestCalls.unaryCall(EMPLOYEE_METHOD))).isTrue();
        assertThat(policy.isEmployeeOnlyMethod(GrpcTestCalls.unaryCall(ANY_AUTHENTICATED_METHOD))).isFalse();
    }

    @Test
    @DisplayName("публичный метод доступен без роли")
    void publicMethodAllowedWithoutRole() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(PUBLIC_METHOD);
        assertDoesNotThrow(() -> policy.checkAccess(call, Context.current()));
    }

    @Test
    @DisplayName("метод вне списков доступен любому аутентифицированному пользователю")
    void unrestrictedMethodAllowedForAnyRole() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(ANY_AUTHENTICATED_METHOD);
        assertDoesNotThrow(() -> policy.checkAccess(call, contextWithRole("CLIENT")));
    }

    @Test
    @DisplayName("EMPLOYEE и ADMIN проходят к employee-only методу")
    void employeeAndAdminAllowed() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(EMPLOYEE_METHOD);
        assertDoesNotThrow(() -> policy.checkAccess(call, contextWithRole("EMPLOYEE")));
        assertDoesNotThrow(() -> policy.checkAccess(call, contextWithRole("ADMIN")));
    }

    @Test
    @DisplayName("CLIENT не проходит к employee-only методу -> NoAccessException")
    void clientDenied() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(EMPLOYEE_METHOD);
        assertThrows(NoAccessException.class,
                () -> policy.checkAccess(call, contextWithRole("CLIENT")));
    }

    @Test
    @DisplayName("нет роли в контексте -> NoAccessException")
    void missingRoleDenied() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(EMPLOYEE_METHOD);
        assertThrows(NoAccessException.class,
                () -> policy.checkAccess(call, Context.current()));
    }

    @Test
    @DisplayName("admin-only метод: EMPLOYEE запрещён, ADMIN разрешён")
    void adminOnlyMethod() {
        ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(ADMIN_METHOD);
        assertThrows(NoAccessException.class,
                () -> policy.checkAccess(call, contextWithRole("EMPLOYEE")));
        assertDoesNotThrow(() -> policy.checkAccess(call, contextWithRole("ADMIN")));
    }
}