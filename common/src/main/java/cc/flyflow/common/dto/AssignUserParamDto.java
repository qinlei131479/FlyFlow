package cc.flyflow.common.dto;

import cc.flyflow.common.dto.flow.Node;
import lombok.Data;

import java.util.Map;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/20 9:11
 */
@Data
public class AssignUserParamDto {

    private Map<String, Object> paramMap;

    private String processInstanceId;

    private Node node;

    private String rootUserId;
    /**
     * 执行人类型
     */
    private Integer type;

    private String flowId;

}
