package cc.flyflow.biz.utils;

import cc.flyflow.biz.config.EmailConfig;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

/**
 * @className: EmailUtil
 * @author: xiaoge
 * @date: 2025/9/2 22:12
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailUtil {
    /**
     * 发送邮件
     *
     * @param email   收件人
     * @param title   标题
     * @param content 内容
     */
    public static void sendEmail(String email, String title, String content) {
        EmailConfig emailConfig = SpringUtil.getBean(EmailConfig.class);


        if (!ObjectUtil.defaultIfNull(emailConfig.getEnable(), false).booleanValue()) {
            return;
        }


        JavaMailSender mailSender = createMailSender();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(emailConfig.getFrom());
        message.setTo(email);
        message.setSubject(title);
        message.setText(content);

        mailSender.send(message);
    }

    /**
     * 创建JavaMailSender实例
     */
    private static JavaMailSender createMailSender() {

        EmailConfig emailConfig = SpringUtil.getBean(EmailConfig.class);

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(emailConfig.getHost());
        sender.setPort(emailConfig.getPort());
        sender.setUsername(emailConfig.getUsername());
        sender.setPassword(emailConfig.getPassword());
        sender.setDefaultEncoding("UTF-8");

        Properties props = sender.getJavaMailProperties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.smtp.auth", "true");
        props.setProperty("mail.smtp.timeout", String.valueOf(emailConfig.getTimeout()));
        props.setProperty("mail.smtp.ssl.enable", String.valueOf(emailConfig.getSslEnable()));

        // 补充SSL配置（针对465端口）
        if (emailConfig.getSslEnable().booleanValue()) {
            props.setProperty("mail.smtp.ssl.enable", "true");
            props.setProperty("mail.smtp.ssl.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        }

        // 开启调试模式，打印与服务器的交互细节
        sender.setJavaMailProperties(props);
        props.setProperty("mail.debug", "true"); // 关键：开启调试日志

        return sender;
    }
}
