package cc.flyflow.biz.config;

import com.mybatisflex.core.audit.AuditMessage;
import com.mybatisflex.core.audit.MessageReporter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/7 23:20
 */
@Slf4j
public class MyMessageReporter implements MessageReporter {

    @Override
    public void sendMessages(List<AuditMessage> messages) {
        for (AuditMessage message : messages) {
            log.info(">>>>>>Sql Audit: " + message.toString());
        }
    }

}
