package app.application.mapper.base;

import app.domain.model.base.BaseUserModel;

public interface RegisterCommandMapper<T extends BaseUserModel, C> {
    T fromRegister(C command);
}