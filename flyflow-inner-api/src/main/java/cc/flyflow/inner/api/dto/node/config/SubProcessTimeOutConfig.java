package cc.flyflow.inner.api.dto.node.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 子流程中超时设置
 *
 * @author xiaoge
 * @version 1.0
 * @date 2025/1/26 21:30
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SubProcessTimeOutConfig extends FlowDelayTimeConfig {

    /**
     * 是否跳转别的节点
     */
    private Boolean redirectNode = false;
    /**
     * 跳转的目标节点
     */
    private String targetNodeId;
}
