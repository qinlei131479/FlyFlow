package cc.flyflow.biz.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;


@ConfigurationProperties(prefix = "email")
@Configuration
@Data
public class EmailConfig {
    /**
     * 是否启用
     */
    private Boolean enable;

    /**
     * 邮箱服务器地址
     */
    private String host;

    /**
     * 邮箱服务器端口
     */
    private Integer port;

    /**
     * 邮箱账号
     */
    private String username;

    /**
     * 邮箱密码/授权码
     */
    private String password;

    /**
     * 邮箱发送者
     */
    private String from;

    /**
     * 邮箱发送超时时间(毫秒)
     */
    private Integer timeout;

    /**
     * 是否启用SSL
     */
    private Boolean sslEnable;


}
