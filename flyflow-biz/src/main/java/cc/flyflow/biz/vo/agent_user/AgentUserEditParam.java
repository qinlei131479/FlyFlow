package cc.flyflow.biz.vo.agent_user;

import lombok.Data;

/**
 * 创建代理用户参数
 * @className: AgentUserQueryListParam
 * @author: zhj
 * @date: 2025/7/18 20:27
 * @Version: 1.0
 * @description:
 */
@Data
public class AgentUserEditParam extends AgentUserCreateParam{

    /**
     * 主键id
     */
    private String id;

}
