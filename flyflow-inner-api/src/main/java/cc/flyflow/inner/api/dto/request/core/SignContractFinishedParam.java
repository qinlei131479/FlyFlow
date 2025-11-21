package cc.flyflow.inner.api.dto.request.core;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 签署合同完成参数
 *
 * @className: SignContractFinishedParam
 * @author: xiaoge
 * @date: 2025/9/23 20:46
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SignContractFinishedParam {

    private String processInstanceId;
    private String flowId;
    private String nodeId;
}
