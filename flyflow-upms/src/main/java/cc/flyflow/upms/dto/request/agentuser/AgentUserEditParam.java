package cc.flyflow.upms.dto.request.agentuser;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 修改代理用户参数
 *
 * @className: AgentUserQueryListParam
 * @author: xiaoge
 * @date: 2025/7/18 20:27
 * @Version: 1.0
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AgentUserEditParam extends AgentUserCreateParam {

    /**
     * 主键id
     */
    @NotNull
    @NotBlank
    private String id;

}
