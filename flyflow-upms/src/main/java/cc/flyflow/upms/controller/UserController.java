package cc.flyflow.upms.controller;

import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.dto.request.*;
import cc.flyflow.upms.dto.response.CurrentUserDetail;
import cc.flyflow.upms.dto.response.UserDetailVO;
import cc.flyflow.upms.dto.response.UserListDto;
import cc.flyflow.upms.service.ILocalUserService;
import cc.flyflow.upms.service.IOrgService;
import cc.flyflow.upms.service.IUserBizService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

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


    /**
     * 创建用户
     *
     * @param user
     * @return
     */


    @SaCheckPermission({"sys:user:add"})
    @Operation(summary = "创建用户", description = "创建用户")
    @PostMapping("create")
    public R<String> create(@RequestBody CreateUserDto user) {
        return localUserService.createUser(user);
    }

    /**
     * 修改用户
     *
     * @param user
     * @return
     */


    @SaCheckPermission({"sys:user:edit"})
    @Operation(summary = "修改用户", description = "修改用户")
    @PutMapping("edit")
    public R<Object> editUser(@RequestBody EditUserDto user) {
        return localUserService.editUser(user);
    }


    /**
     * 修改密码
     *
     * @param user
     * @return
     */
    @SaCheckPermission({"sys:user:reset_pwd"})
    @Operation(summary = "修改密码", description = "修改密码")
    @PostMapping("password")
    public R<Object> password(@RequestBody EditUserPasswordDto user) {
        return localUserService.password(user);
    }

    /**
     * 修改状态
     *
     * @param user
     * @return
     */
    @SaCheckPermission({"sys:user:editstatus"})
    @Operation(summary = "修改状态", description = "修改状态")
    public R<Object> status(@RequestBody EditUserStatusDto user) {
        return localUserService.status(user);
    }

    /**
     * 获取当前用户详细信息
     *
     * @return
     */

    @Operation(summary = "获取当前用户详细信息", description = "获取当前用户详细信息")
    @SneakyThrows
    @WebResponseEncrypt
    @GetMapping("getCurrentUserDetail")
    public R<CurrentUserDetail> getCurrentUserDetail() {

        return userBizService.getCurrentUserDetail();

    }

    /**
     * 获取用户详细信息
     *
     * @param user
     * @return
     */

    @Operation(summary = "获取用户详细信息", description = "获取用户详细信息")
    @GetMapping("getUserDetail")
    public R<UserDetailVO> getUserDetail(String userId) {
        return orgService.getUserDetail(userId);
    }


    /**
     * 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */


    @Operation(summary = "查询用户列表", description = "查询用户列表")
    @PostMapping("queryList")
    public R<PageResultDto<UserListDto>> queryList(@RequestBody UserListQueryVO userListQueryVO) {
        return userBizService.queryList(userListQueryVO);
    }


}
