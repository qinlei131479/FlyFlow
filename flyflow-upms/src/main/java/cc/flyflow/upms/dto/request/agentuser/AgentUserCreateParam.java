package cc.flyflow.upms.dto.request.agentuser;

import cc.flyflow.outer.api.dto.form.NodeUser;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 创建代理用户参数
 *
 * @className: AgentUserQueryListParam
 * @author: xiaoge
 * @date: 2025/7/18 20:27
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AgentUserCreateParam {

    /**
     * 状态
     */
    @NotNull
    private Integer status;

    /**
     * 被代理人完整参数
     */
    @NotNull
    @Size(min = 1, max = 1)
    private List<NodeUser> userContent;


    /**
     * 代理人完整参数
     */
    @NotNull
    @Size(min = 1, max = 1)
    private List<NodeUser> targetUserContent;

    /**
     * 代理时间
     */
    @NotNull
    @Size(min = 2, max = 2)
    private List<String> dateRange;

}
