package cc.flyflow.server.config.interceptor;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.exception.WebVersionLowException;
import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.comparator.VersionComparator;
import cn.hutool.core.text.CharSequenceUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * @author Huijun Zhao
 * @description
 * @date 2023-08-04 10:20
 */
@Configuration
@Slf4j
@Order(200)
public class VersionInterceptor implements WebMvcConfigurer {


    //创建缓存，默认10秒过期
    public static final TimedCache<String, String> timedCache = CacheUtil.newTimedCache(10000);
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @PostConstruct
    public void init() {
        timedCache.schedulePrune(3000);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                        String flyflowVersion = request.getHeader("FlyflowVersion");
                        log.debug("前端请求版本号：{}", flyflowVersion);
                        if (CharSequenceUtil.isBlank(flyflowVersion)) {
                            return true;
                        }
                        String version = timedCache.get(FlyFlowConstant.RedisKeyClass.VERSION_REDIS_KEY, false);
                        log.debug("本地缓存获取的版本号:{}", version);
                        if (CharSequenceUtil.isBlank(version)) {
                            version = stringRedisTemplate.opsForValue().get(FlyFlowConstant.RedisKeyClass.VERSION_REDIS_KEY);
                            log.debug("从redis中获取的版本号:{}", version);
                            if (CharSequenceUtil.isBlank(version)) {
                                return true;
                            }
                            timedCache.put(FlyFlowConstant.RedisKeyClass.VERSION_REDIS_KEY, version);
                        }
                        // 1
                        int compare = VersionComparator.INSTANCE.compare(flyflowVersion, version);
                        if (compare < 0) {
                            throw new WebVersionLowException(ResultCode.WEB_VERSION_LOW);
                        }
                        return true;
                    }
                })
                .addPathPatterns("/process/**", "/process-instance/**", "/qw/**", "/task/**");
    }


}
