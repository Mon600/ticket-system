package app.domain.port.repository.base;

import app.domain.model.base.BaseModel;

import java.util.UUID;

public interface BaseRepository <T extends BaseModel> {
    T save(T model);

    T saveAndFlush(T model);

    T findById(UUID uuid);

    T delete(UUID uuid);

    T edit(T model);
}