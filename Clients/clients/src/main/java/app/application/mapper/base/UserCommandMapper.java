package app.application.mapper.base;

import app.application.cases.auth.base.BaseRegisterCommand;
import app.application.cases.user.commands.EditCommand;
import app.domain.model.base.BaseUserModel;

/**
 *
 * @param <T> - DomainUserType
 * @param <R> - RegisterCommand
 */
public interface UserCommandMapper<T extends BaseUserModel, R extends BaseRegisterCommand> {
    T fromRegister(R command);
    T fromEdit(EditCommand command);
}