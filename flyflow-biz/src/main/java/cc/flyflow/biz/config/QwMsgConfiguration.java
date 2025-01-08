package cc.flyflow.biz.config;

import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/26 9:40
 */
@Configuration
@ConditionalOnExpression("#{environment['qw.config.app-corp-id']!=null}")
public class QwMsgConfiguration {

    @Value(value = "${qw.config.app-corp-id}")
    private String appCorpId;


    @Value("${qw.config.app-secret}")
    private String appSecret;


    @Value("${qw.config.agent-id}")
    private Integer agentId;


    @Bean("cpBizMsgServiceApp")
    @ConditionalOnMissingBean(name = "cpServiceApp") //此处是为了排除对接企微里的初始化bean
    public WxCpServiceImpl wxCpService() {
        WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
        // 设置微信企业号的appid
        config.setCorpId(appCorpId);
        // 设置微信企业号的app corpSecret
        config.setCorpSecret(appSecret);
        // 设置微信企业号应用ID
        config.setAgentId(agentId);

        WxCpServiceImpl wxCpService = new WxCpServiceImpl();
        wxCpService.setWxCpConfigStorage(config);
        return wxCpService;
    }

}
