package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserQueryDto;
import cc.flyflow.upms.dto.request.CreateUserDto;
import cc.flyflow.upms.dto.request.EditUserDto;
import cc.flyflow.upms.dto.request.EditUserPasswordDto;
import cc.flyflow.upms.dto.request.EditUserStatusDto;
import cc.flyflow.upms.dto.response.UserListDto;
import cc.flyflow.upms.entity.User;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface ILocalUserService extends IService<User> {


    /**
     * 修改密码
     *
     * @param user
     * @return
     */
    R<Object> password(EditUserPasswordDto user);

    /**
     * 修改用户状态
     *
     * @param user
     * @return
     */
    R<Object> status(EditUserStatusDto user);


    /**
     * 创建用户
     *
     * @param userBizVO
     * @return
     */
    R<String> createUser(CreateUserDto userBizVO);

    /**
     * 修改用户
     *
     * @param userBizVO
     * @return
     */
    R<Object> editUser(EditUserDto userBizVO);


    /**
     * 查询本地数据库用户列表
     *
     * @param userListQueryVO 查询参数
     * @return
     */
    PageResultDto<UserListDto> queryLocalList(UserQueryDto userListQueryVO);


}
