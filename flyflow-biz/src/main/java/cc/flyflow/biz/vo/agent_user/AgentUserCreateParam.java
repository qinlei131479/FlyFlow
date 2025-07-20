package cc.flyflow.biz.vo.agent_user;

import cc.flyflow.common.dto.flow.NodeUser;
import lombok.Data;

import java.util.List;

/**
 * 创建代理用户参数
 * @className: AgentUserQueryListParam
 * @author: zhj
 * @date: 2025/7/18 20:27
 * @Version: 1.0
 * @description:
 */
@Data
public class AgentUserCreateParam {

    /**
     * 状态
     */
    private Integer status;

    /**
     * 被代理人完整参数
     */
    private List<NodeUser> userContent;


    /**
     * 代理人完整参数
     */
    private List<NodeUser> targetUserContent;

    /**
     * 代理时间
     */
    private List<String> dateRange;

}
