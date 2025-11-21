package cc.flyflow.outer.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员撤销流程参数
 * @className: AdminCancelProcessInstanceParam
 * @author: xiaoge
 * @date: 2025/10/17 20:30
 * @Version: 1.0
 * @description:
 */
@Data
public class AdminCancelProcessInstanceParam {
    /**
     * 流程实例id
     */
    @NotBlank
    private String processInstanceId;
    /**
     * 撤销原因
     */
    @NotBlank
    @Size(max = 30,min = 2)
    private String reason;
}
