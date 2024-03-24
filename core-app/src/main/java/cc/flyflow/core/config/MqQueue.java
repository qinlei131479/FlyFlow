package cc.flyflow.core.config;

import cc.flyflow.common.dto.MqQueueObject;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.util.HashUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.noear.folkmq.FolkMQ;
import org.noear.folkmq.client.MqClient;
import org.noear.folkmq.client.MqMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-12 11:02
 */
@Component
@Slf4j
public class MqQueue {


    @Value("${folkMq.url}")
    private String folkMqUrl;

    @Value("${folkMq.name}")
    private String folkMqName;


    @Value("${folkMq.ak}")
    private String folkMqAk;


    @Value("${folkMq.sk}")
    private String folkMqSk;


    private static MqClient client;

    @PostConstruct
    @SneakyThrows
    public void init() {
        //客户端
        client = FolkMQ.createClient(folkMqUrl)
                .nameAs(folkMqName)
                .config(c -> c.metaPut("ak", folkMqAk).metaPut("sk", folkMqSk))
                .connect();


    }

    @SneakyThrows
    public static void send(Object o, String url, String tenantId, String processInstanceId) {
        if (StrUtil.isBlank(processInstanceId)) {
            log.info("请求地址：{} processInstanceId empty 参数:{}", url, JsonUtil.toJSONString(o));
        }

        synchronized (processInstanceId.intern()) {


            int hash = Math.abs(HashUtil.apHash(processInstanceId));
            int i = hash % 10;
            log.info("存入队列数据：参数 {}  请求地址 {} 租户id {} 队列：{}", JsonUtil.toJSONString(o), url, tenantId,i);


            MqQueueObject mqQueueObject = new MqQueueObject();
            mqQueueObject.setObject(o);
            mqQueueObject.setUrl(url);
            mqQueueObject.setTenantId(tenantId);
            mqQueueObject.setProcessInstanceId(processInstanceId);
            String key = IdUtil.fastSimpleUUID();
            mqQueueObject.setKey(key);

            String topic = SpringUtil.getProperty("folkMq.topic");
            client.publish(StrUtil.format("{}[{}]",topic,i),
                    new MqMessage(JsonUtil.toJSONString(mqQueueObject)).sequence(true));
        }

    }

}
