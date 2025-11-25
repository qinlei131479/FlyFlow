package cc.flyflow.inner.api.dto.node;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: CrossTenantApproveNode
 * @author: xiaoge
 * @date: 2025/6/22 3:53
 * @Version: 1.0
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
@JsonTypeName("20")
public class CrossTenantApproveNode extends ApproveNode {

}
