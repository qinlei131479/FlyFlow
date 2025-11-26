package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.dto.request.agentuser.AgentUserCreateParam;
import cc.flyflow.upms.dto.request.agentuser.AgentUserEditParam;
import cc.flyflow.upms.dto.response.AgentUserQueryListResult;

/**
 * @className: IAgentUserBizService
 * @author: xiaoge
 * @date: 2025/7/18 20:26
 * @Version: 1.0
 * @description:
 */
public interface IAgentUserBizService {
    /**
     * 查询代理用户列表
     *
     * @param param
     * @return
     */
    R<PageResultDto<AgentUserQueryListResult>> queryList(PageQueryDto param);

    /**
     * 创建代理人
     *
     * @param agentUserCreateParam
     * @return
     */
    R<Object> create(AgentUserCreateParam agentUserCreateParam);

    /**
     * 修改代理人
     *
     * @param agentUserEditParam
     * @return
     */
    R<Object> edit(AgentUserEditParam agentUserEditParam);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    R<Object> delete(String id);
}
