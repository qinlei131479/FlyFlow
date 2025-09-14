package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IAgentUserBizService;
import cc.flyflow.biz.vo.agent_user.AgentUserCreateParam;
import cc.flyflow.biz.vo.agent_user.AgentUserEditParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListResult;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 代理用户控制器
 */

@RestController
@RequestMapping(value = {"agent-user"})
public class AgentUserController {

    @Resource
    private IAgentUserBizService agentUserBizService;

    /**
     * 查询代理用户列表
     *
     * @param param
     * @return
     */
    @PostMapping("queryList")
    public R<PageResultDto<AgentUserQueryListResult>> queryList(@RequestBody AgentUserQueryListParam param) {
        return agentUserBizService.queryList(param);
    }

    /**
     * 创建代理人
     *
     * @param agentUserCreateParam
     * @return
     */
    @SaCheckPermission({"sys:agent_user:add"})
    @PostMapping("create")
    public R create(@RequestBody AgentUserCreateParam agentUserCreateParam) {
        return agentUserBizService.create(agentUserCreateParam);
    }

    /**
     * 修改代理人
     *
     * @param agentUserEditParam
     * @return
     */
    @SaCheckPermission({"sys:agent_user:edit"})
    @PutMapping("edit")
    public R edit(@RequestBody AgentUserEditParam agentUserEditParam) {
        return agentUserBizService.edit(agentUserEditParam);
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @SaCheckPermission({"sys:agent_user:delete"})
    @DeleteMapping("/delete/{id}")
    public R delete(@PathVariable("id") String id) {
        return agentUserBizService.delete(id);
    }


}
