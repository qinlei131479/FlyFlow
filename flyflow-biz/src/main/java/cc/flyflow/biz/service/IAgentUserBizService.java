package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.agent_user.AgentUserCreateParam;
import cc.flyflow.biz.vo.agent_user.AgentUserEditParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListResult;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;

/**
 * @className: IAgentUserBizService
 * @author: zhj
 * @date: 2025/7/18 20:26
 * @Version: 1.0
 * @description:
 */
public interface IAgentUserBizService {
    /**
     * 查询代理用户列表
     * @param param
     * @return
     */
    R<PageResultDto<AgentUserQueryListResult>> queryList(AgentUserQueryListParam param);

    /**
     * 创建代理人
     * @param agentUserCreateParam
     * @return
     */
    R create(AgentUserCreateParam agentUserCreateParam);
    /**
     * 修改代理人
     * @param agentUserEditParam
     * @return
     */
    R edit(AgentUserEditParam agentUserEditParam);

    /**
     * 删除
     * @param id
     * @return
     */
    R delete(String id);
}
