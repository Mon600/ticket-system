package app.api.grpc.interceptor.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;


@DisplayName("AuthProperties: сборка правил доступа из конфигурации")
class AuthPropertiesTest {

    private AuthProperties.MethodRule rule(List<String> methods, Set<String> roles) {
        AuthProperties.MethodRule rule = new AuthProperties.MethodRule();
        rule.setMethods(methods);
        rule.setRoles(roles);
        return rule;
    }

    @Test
    @DisplayName("по умолчанию всё закрыто: списки пусты")
    void emptyByDefault() {
        AuthProperties properties = new AuthProperties();
        properties.init();

        assertThat(properties.isPublic("Any/Method")).isFalse();
        assertThat(properties.isEmployeeOnly("Any/Method")).isFalse();
        assertThat(properties.getAllowedRoles("Any/Method")).isEmpty();
    }

    @Test
    @DisplayName("init строит карту метод -> роли")
    void buildsMethodRolesMap() {
        AuthProperties properties = new AuthProperties();
        properties.setEmployeesOnlyMethods(List.of(
                rule(List.of("AdminService/DeleteEmployee", "AdminService/GetAllClients"),
                        Set.of("ADMIN"))));
        properties.init();

        assertThat(properties.isEmployeeOnly("AdminService/DeleteEmployee")).isTrue();
        assertThat(properties.isEmployeeOnly("AdminService/GetAllClients")).isTrue();
        assertThat(properties.getAllowedRoles("AdminService/DeleteEmployee")).containsExactly("ADMIN");
        assertThat(properties.isEmployeeOnly("AdminService/Unknown")).isFalse();
    }

    @Test
    @DisplayName("роли одного метода из разных правил объединяются")
    void mergesRolesAcrossRules() {
        AuthProperties properties = new AuthProperties();
        properties.setEmployeesOnlyMethods(List.of(
                rule(List.of("EmployeeService/GetById"), Set.of("EMPLOYEE")),
                rule(List.of("EmployeeService/GetById"), Set.of("ADMIN"))));
        properties.init();

        assertThat(properties.getAllowedRoles("EmployeeService/GetById"))
                .containsExactly("EMPLOYEE", "ADMIN");
    }

    @Test
    @DisplayName("пробелы в именах методов обрезаются")
    void trimsMethodNames() {
        AuthProperties properties = new AuthProperties();
        properties.setEmployeesOnlyMethods(List.of(
                rule(List.of("  AdminService/GetAllEmployees  "), Set.of("ADMIN"))));
        properties.init();

        assertThat(properties.isEmployeeOnly("AdminService/GetAllEmployees")).isTrue();
    }

    @Test
    @DisplayName("isPublic работает по списку publicMethods")
    void publicMethods() {
        AuthProperties properties = new AuthProperties();
        properties.setPublicMethods(Set.of("ClientAuthService/Login"));
        properties.init();

        assertThat(properties.isPublic("ClientAuthService/Login")).isTrue();
        assertThat(properties.isPublic("ClientAuthService/Register")).isFalse();
    }
}