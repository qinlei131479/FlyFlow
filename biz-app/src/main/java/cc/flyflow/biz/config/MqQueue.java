package cc.flyflow.biz.config;

import cc.flyflow.biz.service.IRemoteService;
import cc.flyflow.common.dto.MqQueueObject;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.noear.folkmq.FolkMQ;
import org.noear.folkmq.client.MqClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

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


    @Value("${folkMq.topic}")
    private String folkMqTopic;

    @Value("${folkMq.ak}")
    private String folkMqAk;


    @Value("${folkMq.sk}")
    private String folkMqSk;




    private static MqClient client;

    @Resource
    private IRemoteService remoteService;

    @PostConstruct
    @SneakyThrows
    public void init() {
        //客户端
        client = FolkMQ.createClient(folkMqUrl)
                .nameAs(folkMqName)
                .config(c->c.metaPut("ak", folkMqAk).metaPut("sk", folkMqSk))

                .connect();

        //订阅

        for(int i=0;i<10;i++){

            client.subscribe(StrUtil.format("{}[{}]",folkMqTopic,i), message -> {
                String content = message.getContent();
                MqQueueObject mqQueueObject = JsonUtil.parseObject(content, MqQueueObject.class);
                String url = mqQueueObject.getUrl();
//            String post = BizHttpUtil.post(mqQueueObject.getObject(), url, mqQueueObject.getTenantId());

                String methodName = StrUtil.subAfter(url, "/", true);

                Method method = getMethod(remoteService.getClass(), methodName);
                String tenantId = mqQueueObject.getTenantId();
                TenantUtil.put(tenantId);


                try {
                    log.info("收到消息 methodName:{}  {}", methodName,JsonUtil.toJSONString(mqQueueObject));

                    Parameter[] parameters = method.getParameters();
                    Class<?> type = parameters[0].getType();

                    Object object = mqQueueObject.getObject();
                    String jsonString = JsonUtil.toJSONString(object);
                    Object o = JsonUtil.parseObject(jsonString, type);
                    log.info("参数：{}",JsonUtil.toJSONString(o));
                    R r = ReflectUtil.invoke(remoteService, methodName, o);
                    log.info("消息执行结束:{}",JsonUtil.toJSONString(r));
                    if (!r.isOk()) {
                        throw new RuntimeException("调用biz失败");
                    }
                }catch (Throwable e){
                    log.error("消息执行异常:",e);
                    throw new RuntimeException(e);
                }finally {
                    TenantUtil.clear();
                }
            });
        }


    }

    /**
     * 获取目标方法
     *
     * @param proxyObject
     * @param methodStr
     * @return
     */
    private Method getMethod(Class proxyObject, String methodStr) {
        Method[] methods = proxyObject.getMethods();

        for (Method method : methods) {
            if (method.getName().equalsIgnoreCase(methodStr)) {
                return method;
            }
        }

        return null;
    }

}
