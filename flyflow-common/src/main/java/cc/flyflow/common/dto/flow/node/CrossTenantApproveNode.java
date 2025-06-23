package cc.flyflow.common.dto.flow.node;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;

/**
 * @className: CrossTenantApproveNode
 * @author: zhj
 * @date: 2025/6/22 3:53
 * @Version: 1.0
 * @description:
 */
@Data
@JsonTypeName("20")
public class CrossTenantApproveNode extends ApproveNode{
    /**
     * 其他租户id
     */
    private String targetTenantId;
    /**
     *  其他租户名称
     */
    private String targetTenantName;
}
