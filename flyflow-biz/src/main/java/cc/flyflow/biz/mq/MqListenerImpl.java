package cc.flyflow.biz.mq;

import cc.flyflow.biz.middle.MessageAsyncHandler;
import cc.flyflow.biz.strategy.message.ThirdMessageStrategy;
import cc.flyflow.biz.utils.EmailUtil;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.ProcessInstanceVariableDto;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @className: MqListener
 * @author: xiaoge
 * @date: 2025/11/20 21:23
 * @Version: 1.0
 * @description:
 */
@Component("bizMqListener")
public class MqListenerImpl implements MqListenerApi {

    @Resource
    private MessageAsyncHandler messageAsyncHandler;
    /**
     * 消费消息
     *
     * @param topic
     * @param object
     * @return
     */
    @Override
    public boolean consume(String topic, Object object) {
        if(StrUtil.equals(topic, MqProducerApi.MESSAGE_TOPIC)){
            messageAsyncHandler.sendMessage((MessageDto) object);
            return true;
        }
        if(StrUtil.equals(topic, MqProducerApi.THIRD_MESSAGE_TOPIC)){
            //对接第三方发送消息
            Map<String, ThirdMessageStrategy> thirdMessageStrategyMap = SpringUtil.getBeansOfType(ThirdMessageStrategy.class);
            for (Map.Entry<String, ThirdMessageStrategy> thirdMessageStrategyEntry : thirdMessageStrategyMap.entrySet()) {
                thirdMessageStrategyEntry.getValue().sendMessage((MessageDto) object);
            }
            return true;
        }
        if(StrUtil.equals(topic, MqProducerApi.EMAIL_MESSAGE_TOPIC)){
            MessageDto messageDto = (MessageDto) object;
            String userId = messageDto.getUserId();
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, messageDto.getCurrentUserTenantId());
            String email = Opt.ofNullable(userDto).map(UserDto::getEmail).orElse(null);
            if (CharSequenceUtil.isNotBlank(email)) {
                EmailUtil.sendEmail(email, messageDto.getTitle(), messageDto.getContent());
            }
            return true;
        }
        if(StrUtil.equals(topic,MqProducerApi.FLOW_VARIABLE_TOPIC)){
            ProcessInstanceVariableDto processInstanceVariableDto= (ProcessInstanceVariableDto) object;
            TenantUtil.setAndReverse(processInstanceVariableDto.getTenantId(), () -> {
                BizApi remoteService = SpringUtil.getBean(BizApi.class);
                remoteService.variableUpdatedEvent(processInstanceVariableDto).checkOk();

            });

            return true;
        }
        return true;
    }
}
