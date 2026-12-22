package app.application.mapper.base;

import app.domain.model.base.BaseModel;


/**
 *  Mapper Application <-> Domain
 * @param <CrC> - Creation command model type
 * @param <D> - Domain model type
 */
public interface CommandMapper<CrC, D extends BaseModel> {
    D toDomainFromCreation(CrC command);
}