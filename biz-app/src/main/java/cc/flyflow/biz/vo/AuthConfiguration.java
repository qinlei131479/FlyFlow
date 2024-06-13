package cc.flyflow.biz.vo;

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
     * 默认login 就是登录认证
     * 也可以是header  就是从header取值 jwt认证
     */
    private String type;
    /**
     * jwt加密key type==header有效
     */
    private String key;
    /**
     * 限制的ip地址  可以为空   type==header有效
     */
    private List<String> ipList;

}
