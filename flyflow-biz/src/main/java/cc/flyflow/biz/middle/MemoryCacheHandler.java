package cc.flyflow.biz.middle;

import cc.flyflow.inner.api.api.CacheApi;
import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import org.springframework.stereotype.Component;

/**
 * 内存缓存
 */
@Component
public class MemoryCacheHandler implements CacheApi {

    private final TimedCache<String, Object> timedCache = CacheUtil.newTimedCache(10000);

    @Override
    public void put(String key, Object value) {
        timedCache.put(key,value);
    }

    @Override
    public Object get(String key) {
        return timedCache.get(key);
    }
}
