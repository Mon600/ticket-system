package app.domain.port.storage.base;


public interface BaseStorageRepository<V> {
    V getByKey(String key);
    V getByKeyAndDelete(String key);
    void putCache(String key, V value);
    void deleteCache(String key);
}