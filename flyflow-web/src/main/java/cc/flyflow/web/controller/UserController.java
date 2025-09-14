package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.User;
import cc.flyflow.biz.local.service.ILocalOrgService;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.service.IOrgService;
import cc.flyflow.biz.service.IUserBizService;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.biz.vo.UserListQueryVO;
import cc.flyflow.common.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 用户接口
 */

@Tag(name = "用户接口", description = "用户接口")
@RestController
@RequestMapping(value = {"user"})
public class UserController {

    @Resource
    private ILocalUserService localUserService;

    @Resource
    private IUserBizService userBizService;
    @Resource
    private IOrgService orgService;

    @Resource
    private ILocalOrgService localOrgService;


    /**
     * 创建用户
     * @param user
     * @return
     */




    @SaCheckPermission({"sys:user:add"})
    @Operation(summary = "创建用户", description = "创建用户")
    @PostMapping("create")
    public R create(@RequestBody UserBizVO user){
        return localUserService.createUser(user);
    }
    /**
     * 修改用户
     * @param user
     * @return
     */



    @SaCheckPermission({"sys:user:edit"})
    @Operation(summary = "修改用户", description = "修改用户")
    @PutMapping("edit")
    public R editUser(@RequestBody UserBizVO user){
        return localUserService.editUser(user);
    }



    /**
     * 修改密码
     * @param user
     * @return
     */
    @SaCheckPermission({"sys:user:reset_pwd"})
    @Operation(summary = "修改密码", description = "修改密码")
    @PostMapping("password")
    public R password(@RequestBody User user){
        return localUserService.password(user);
    }
    /**
     * 修改状态
     * @param user
     * @return
     */
    @SaCheckPermission({"sys:user:editstatus"})
    @Operation(summary = "修改状态", description = "修改状态")
    public R status(@RequestBody User user){
        return localUserService.status(user);
    }

    /**
     * 获取当前用户详细信息
     *

     * @return
     */

    @Operation(summary = "获取当前用户详细信息", description = "获取当前用户详细信息")
    @SneakyThrows
    @GetMapping("getCurrentUserDetail")
    public R getCurrentUserDetail() {

        return userBizService.getCurrentUserDetail();

    }

    /**
     * 获取用户详细信息
     * @param user
     * @return
     */

    @Operation(summary = "获取用户详细信息", description = "获取用户详细信息")
    @GetMapping("getUserDetail")
    public R getUserDetail(String userId){
        return orgService.getUserDetail(userId);
    }


    /**
     * 查询用户列表
     * @param userListQueryVO
     * @return
     */




    @Operation(summary = "查询用户列表", description = "查询用户列表")
    @PostMapping("queryList")
    public R queryList(@RequestBody UserListQueryVO userListQueryVO){
        return userBizService.queryList(userListQueryVO);
    }
    /**
     * 删除用户
     * @param userListQueryVO
     * @return
     */


    /**
     * 不能删除用户  因为流程中都使用了
     * @param userListQueryVO
     * @return
     */
    @Operation(summary = "删除用户", description = "删除用户")
    public R delete(@RequestBody User userListQueryVO){
        return localOrgService.delete(userListQueryVO);
    }
}
