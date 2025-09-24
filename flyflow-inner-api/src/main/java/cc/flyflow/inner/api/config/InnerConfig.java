package cc.flyflow.inner.api.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @className: InnerConfig
 * @author: zhj
 * @date: 2025/9/24 9:40
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Data
public class InnerConfig {

    private Boolean supportRecursionRtDb;

    private static final InnerConfig INSTANCE = new InnerConfig();

    public static InnerConfig getInstance() {
        return INSTANCE;
    }
}
