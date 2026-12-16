package app.application.mapper.base;

import app.application.cases.user.commands.EditCommand;
import app.domain.model.base.BaseUserModel;

/**
 *
 * @param <T> - DomainUserType

 */
public interface UserCommandMapper<T extends BaseUserModel> {
    T fromEdit(EditCommand command);
}