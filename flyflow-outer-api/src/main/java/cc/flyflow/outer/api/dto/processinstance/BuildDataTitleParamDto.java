package cc.flyflow.outer.api.dto.processinstance;

import lombok.Data;

import java.util.Map;

/**
 * 构造数据标题参数
 *
 * @className: BuildDataTitleParamDto
 * @author: xiaoge
 * @date: 2025/7/7 22:46
 * @Version: 1.0
 * @description:
 */
@Data
public class BuildDataTitleParamDto {

    private String flowId;
    private String tenantId;
    private String startUserId;
    private Map<String, Object> variables;

}
