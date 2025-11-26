package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.dto.request.agentuser.AgentUserCreateParam;
import cc.flyflow.upms.dto.request.agentuser.AgentUserEditParam;
import cc.flyflow.upms.dto.response.AgentUserQueryListResult;
import cc.flyflow.upms.service.IAgentUserBizService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 代理用户控制器
 *
 * @author xiaoge
 */

@RestController
@RequestMapping(value = {"agent-user"})
@RequiredArgsConstructor
public class AgentUserController {

    private final IAgentUserBizService agentUserBizService;

    /**
     * 查询代理用户列表
     *
     * @param param
     * @return
     */
    @PostMapping("queryList")
    public R<PageResultDto<AgentUserQueryListResult>> queryList(@Validated @RequestBody PageQueryDto param) {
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
    public R<Object> create(@Validated @RequestBody AgentUserCreateParam agentUserCreateParam) {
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
    public R<Object> edit(@Validated @RequestBody AgentUserEditParam agentUserEditParam) {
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
    public R<Object> delete(@PathVariable("id") String id) {
        return agentUserBizService.delete(id);
    }


}
