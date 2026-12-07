package fnote2.common.cache;

import java.util.Map;

/**
 * @author dozr83
 */
public interface FlyCache<T> {
    T get(final String key);

    void put(final String key, final Object obj, long cacheLife);

    long ttl(final String key);

    void invalidateAll();

    void invalidate(String key);

    Map<String, T> asMap();
}
