package cc.flyflow.common.dto.node;

import lombok.Data;

/**
 * 需要其他节点选择人员的节点配置
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/20 18:50
 */
@Data
public class SelectUserNodeConfigDto {
    /**
     * 可以指定人员的节点id
     */
    private String nodeId;
    /**
     * 当前节点的人员范围配置
     */
    private Object scopeConfig;

}
