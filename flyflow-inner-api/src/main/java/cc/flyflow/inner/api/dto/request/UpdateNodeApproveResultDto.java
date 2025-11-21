package cc.flyflow.inner.api.dto.request;

import lombok.Data;

/**
 * 修改节点的审批结果参数
 * @className: UpdateNodeApproveResultDto
 * @author: xiaoge
 * @date: 2025/11/12 14:48
 * @Version: 1.0
 * @description:
 */
@Data
public class UpdateNodeApproveResultDto {

    private String processInstanceId;

    private String mainNodeId;

    private String nodeId;

    private String mainNodeUniqueId;


    private Integer approveResult;
}
