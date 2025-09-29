package cc.flyflow.biz.strategy.message.third;

import cc.flyflow.biz.strategy.message.ThirdMessageStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.YesNoEnum;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.api.WxCpMessageService;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/26 9:46
 */
@Slf4j
@Component
@ConditionalOnBean(value = WxCpServiceImpl.class, name = "cpBizMsgServiceApp")
public class QwThirdMessageImpl implements ThirdMessageStrategy, InitializingBean {

    @Resource
    private WxCpServiceImpl cpBizMsgServiceApp;


    @Value("${qw.config.agent-id}")
    private Integer agentId;


    /**
     * 发送消息
     *
     * @param messageDto
     */
    @SneakyThrows
    @Override
    public void sendMessage(MessageDto messageDto) {

        try {
            String userId = messageDto.getUserId();
            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());
            if (user == null || Convert.toInt(user.getQwAccount(), YesNoEnum.NO.getValue()) == YesNoEnum.NO.getValue().intValue()) {
                return;
            }
            String phone = user.getPhone();

            //根据手机号获取企微对应的id
            String wxCpUserId = cpBizMsgServiceApp.getUserService().getUserId(phone);
            log.info("获取用户：{} 的企微对应的用户id：{}", userId, wxCpUserId);
            if (StrUtil.isBlank(wxCpUserId)) {
                return;
            }


            WxCpMessageService messageService = cpBizMsgServiceApp.getMessageService();
            WxCpMessage message = new WxCpMessage();
            message.setToUser(wxCpUserId);
            message.setMsgType("text");
            message.setAgentId(agentId);
            message.setTitle(messageDto.getTitle());
            message.setContent(messageDto.getContent());

            WxCpMessageSendResult send = messageService.send(message);
            log.info("发送企微消息 返回值：{}", JsonUtil.toJSONString(send));
        } catch (Exception e) {
            log.error("发送企微消息异常:", e);
        }
    }

    /**
     * Invoked by the containing {@code BeanFactory} after it has set all bean properties
     * and satisfied {@link BeanFactoryAware}, {@code ApplicationContextAware} etc.
     * <p>This method allows the bean instance to perform validation of its overall
     * configuration and final initialization when all bean properties have been set.
     *
     * @throws Exception in the event of misconfiguration (such as failure to set an
     *                   essential property) or if initialization fails for any other reason
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("qwThirdMessage");
    }
}
