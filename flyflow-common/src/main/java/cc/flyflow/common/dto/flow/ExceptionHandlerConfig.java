package cc.flyflow.common.dto.flow;

import lombok.Data;

/**
 * 异常处理配置
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/30 0:47
 */
@Data
public class ExceptionHandlerConfig {
    /**
     * 1 抛出异常
     * 2 忽略异常
     * 3 终止流程
     * 4 跳转节点
     */
    private Integer defaultRule;
    /**
     * 4的时候 跳转的节点id
     */
    private String defaultJumpNodeId;
    /**
     * 节点下配置的规则
     */
    private java.util.List<NodeRule> rules;

    @Data
    public static class NodeRule {
        /**
         * 1 抛出异常
         * 2 忽略异常
         * 3 终止流程
         * 4 跳转节点
         */
        private Integer rule;
        /**
         * 4的时候 跳转的节点id
         */
        private String jumpNodeId;
        /**
         * http请求返回的code
         */
        private Integer code;
    }
}
