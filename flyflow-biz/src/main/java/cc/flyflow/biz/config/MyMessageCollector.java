package cc.flyflow.biz.config;

import com.mybatisflex.core.audit.AuditMessage;
import com.mybatisflex.core.audit.ConsoleMessageCollector;
import com.mybatisflex.core.audit.MessageCollector;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/7 23:20
 */
@Slf4j
public class MyMessageCollector implements MessageCollector {

    private ConsoleMessageCollector.SqlDebugPrinter printer = (sql, tookTimeMillis) -> {
        if (tookTimeMillis != null) {
           log.info("Flex exec sql took " + tookTimeMillis + " ms >>>  " + sql);
        } else {
          log.info("Flex exec sql >>>  " + sql);
        }
    };

    public MyMessageCollector() {
    }

    public MyMessageCollector(ConsoleMessageCollector.SqlDebugPrinter printer) {
        this.printer = printer;
    }

    @Override
    public void collect(AuditMessage message) {
        printer.print(message.getFullSql(), message.getElapsedTime());
    }

    public interface SqlDebugPrinter {

        void print(String sql, Long tookTimeMillis);

    }
}
