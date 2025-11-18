package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.SelectOrgTreeVo;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.service.IOrgService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组织架构接口
 *
 * @author xiaoge
 */


@Tag(name = "组织架构接口", description = "组织架构接口")
@RestController
@RequestMapping(value = {"org"})
@RequiredArgsConstructor
public class OrgController {

    private final IOrgService orgService;


    /**
     * 按层级查询组织架构树
     *
     * @return 组织架构树数据
     */
    @Operation(summary = "按层级查询组织架构树", description = "按层级查询组织架构树")
    @PostMapping("tree")
    public R<OrgSelectShowVo> getOrgTreeData(@RequestBody SelectOrgTreeVo selectOrgTreeVo) {
        return orgService.getOrgTreeData(selectOrgTreeVo);
    }


    /**
     * 查询所有的组织架构树，不分层
     *
     * @return 组织架构树数据
     */

    @Operation(summary = "查询所有的组织架构树，不分层", description = "查询所有的组织架构树，不分层")
    @GetMapping("treeAll")
    public R<Object> getOrgTreeDataAll(String keywords, Integer status) {
        return orgService.getOrgTreeDataAll(keywords, status);
    }

    /**
     * 模糊搜索用户
     *
     * @param userName 用户名/拼音/首字母
     * @return 匹配到的用户
     */


    @Parameter(name = "userName", description = "用户名/拼音/首字母", in = ParameterIn.QUERY, required = true)
    @Operation(summary = "模糊搜索用户", description = "模糊搜索用户")
    @GetMapping("tree/user/search")
    public R<List<OrgDataVo>> getOrgTreeUser(@RequestParam String userName) {
        return orgService.getOrgTreeUser(userName.trim());
    }


}
