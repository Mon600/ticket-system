package app.application.cases.user;

import app.application.cases.user.base.UserCases;
import app.application.cases.user.results.BaseUserResult;
import app.application.mapper.employee.EmployeeCommandMapper;
import app.application.mapper.employee.EmployeeResultMapper;
import app.domain.model.Employee;
import app.domain.model.RefreshToken;
import app.domain.service.base.RefreshTokenService;
import app.domain.service.base.UserService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeCases extends UserCases<Employee, BaseUserResult> {
    public EmployeeCases(
            UserService<Employee> service,
            EmployeeResultMapper resultMapper,
            EmployeeCommandMapper commandMapper,
            RefreshTokenService<RefreshToken> refreshTokenService
    ) {
        super(service, resultMapper, commandMapper, refreshTokenService);
    }
}