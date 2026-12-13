package app.domain.port.repository.base;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BaseRepository<T> {
    Optional<T> getById(UUID id);

    void save(T model);

    T saveAndFlush(T model);

    void delete(T model);

    List<T> getAll();
}