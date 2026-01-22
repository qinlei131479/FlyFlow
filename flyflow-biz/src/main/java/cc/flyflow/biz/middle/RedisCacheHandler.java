package cc.flyflow.biz.middle;

import cc.flyflow.inner.api.api.CacheApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Redis缓存数据
 */
public class RedisCacheHandler implements CacheApi {


    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public void put(String key, Object value) {
        redisTemplate.opsForValue().set(StrUtil.format(FlyFlowConstant.RedisKeyClass.DB_CACHE,key),value, Duration.ofSeconds(10));
    }

    @Override
    public Object get(String key) {
        return redisTemplate.opsForValue().get(StrUtil.format(FlyFlowConstant.RedisKeyClass.DB_CACHE,key));
    }
}
