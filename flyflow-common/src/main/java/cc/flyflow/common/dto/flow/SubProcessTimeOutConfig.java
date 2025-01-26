package cc.flyflow.common.dto.flow;

import lombok.Data;

/**
 * 子流程中超时设置
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/1/26 21:30
 */
@Data
public class SubProcessTimeOutConfig extends FlowDelayTimeConfig{

    /**
     * 是否跳转别的节点
     */
    private Boolean redirectNode = false;
    /**
     * 跳转的目标节点
     */
    private String targetNodeId;
}
