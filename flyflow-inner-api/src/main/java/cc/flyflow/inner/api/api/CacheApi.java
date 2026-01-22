package cc.flyflow.inner.api.api;

public interface CacheApi {

    void put(String key, Object value);

    Object get(String key);
}
