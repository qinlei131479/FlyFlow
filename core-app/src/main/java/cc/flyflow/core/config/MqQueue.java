package cc.flyflow.core.config;

import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.vo.MqQueueObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-12 11:02
 */
@Component
@Slf4j
public class MqQueue {

    //队列名称
    public static final String REDIS_KEY = "flyflow_queue";

    //队列
    private static final ArrayBlockingQueue<MqQueueObject> ARRAY_BLOCKING_QUEUE = new ArrayBlockingQueue(10000, true);

    //重试次数
    public static final int RETRY_COUNT = 10;

    @PostConstruct
    @SneakyThrows
    public void init() {
        log.info("初始化数据");
        StringRedisTemplate redisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
        Map<Object, Object> flyflowQueue = redisTemplate.opsForHash().entries(REDIS_KEY);
        for (Map.Entry<Object, Object> entry : flyflowQueue.entrySet()) {
            String str = Convert.toStr(entry.getValue());
            MqQueueObject mqQueueObject = JsonUtil.parseObject(str, MqQueueObject.class);
            ARRAY_BLOCKING_QUEUE.put(mqQueueObject);
        }
        log.info("初始化队列数据结束，总共：{}条", flyflowQueue.size());
        ThreadUtil.execute(() -> {
            try {
                while (true) {
                    MqQueueObject take = ARRAY_BLOCKING_QUEUE.take();
                    log.info("开始处理队列数据:{}", JsonUtil.toJSONString(take));
                    //TODO 建议这里可以对接mq重试
                    for (int i = 0; i < RETRY_COUNT; i++) {
                        try {
                            String post = BizHttpUtil.post(take.getObject(), take.getUrl(), take.getTenantId());
                            R r = JsonUtil.parseObject(post, R.class);
                            if (r.isOk()) {
                                redisTemplate.opsForHash().delete(REDIS_KEY, take.getKey());
                                break;
                            }
                            log.error("开始处理第{}次循环数据失败", i);
                            TimeUnit.SECONDS.sleep(2 + i * 2);
                        } catch (Exception e) {
                            log.error("Error", e);
                        }
                        //最后一次了 终止
                        if (i >= RETRY_COUNT-1) {
                            break;
                        }


                    }


                }
            } catch (Exception e) {
                log.error("Error", e);
            }
        });
    }

    @SneakyThrows
    public static void send(Object o, String url, String tenantId, String processInstanceId) {

        log.info("存入队列数据：{} {} {}", JsonUtil.toJSONString(o), url, tenantId);

        if(StrUtil.isBlank(processInstanceId)){
            log.info("请求地址：{} processInstanceId empty 参数:{}",url,JsonUtil.toJSONString(o));
        }

        MqQueueObject mqQueueObject = new MqQueueObject();
        mqQueueObject.setObject(o);
        mqQueueObject.setUrl(url);
        mqQueueObject.setTenantId(tenantId);
        mqQueueObject.setProcessInstanceId(processInstanceId);
        String key = IdUtil.fastSimpleUUID();
        mqQueueObject.setKey(key);
        ARRAY_BLOCKING_QUEUE.put(mqQueueObject);

        StringRedisTemplate redisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
        redisTemplate.opsForHash().put(REDIS_KEY, key, JsonUtil.toJSONString(mqQueueObject));
    }

}
