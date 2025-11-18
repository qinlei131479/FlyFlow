package cc.flyflow.inner.api.dto.request;

import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import lombok.Data;

import java.util.Map;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/20 9:11
 */
@Data
public class AssignUserParamDto {

    private Map<String, Object> paramMap;

    private String processInstanceId;

    private String mainNodeId;

    private SuperUserNode node;

    private String rootUserId;
    /**
     * 执行人类型
     */
    private Integer type;

    private String flowId;

}
