package cc.flyflow.biz.vo;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/12 21:51
 */
@Data
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthConfiguration {
    /**
     * 默认web 就是登录认证
     * 也可以是custom  用户id从header取值
     * {@link FlyFlowConstant.UserAuthType}
     */
    private String type;

    /**
     * 限制的ip地址   空   type==custom有效
     */
    private List<String> ipList;

}
