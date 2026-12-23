package app.api.web.mapper.base;

import app.domain.model.base.BaseModel;

public interface BaseWebMapper <RespT, D extends BaseModel> {
    RespT toResponse(D domain);
}