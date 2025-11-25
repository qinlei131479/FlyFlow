package cc.flyflow.upms.innerapi;


import cc.flyflow.inner.api.api.upms.UserApi;
import cc.flyflow.inner.api.dto.response.LoginUserDto;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.convert.UserConvert;
import cc.flyflow.upms.entity.*;
import cc.flyflow.upms.enums.MenuTypeEnum;
import cc.flyflow.upms.service.*;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.upms.entity.table.DeptUserTableDef.DEPT_USER;
import static cc.flyflow.upms.entity.table.UserLabelTableDef.USER_LABEL;
import static cc.flyflow.upms.entity.table.UserPostTableDef.USER_POST;
import static cc.flyflow.upms.entity.table.UserRoleTableDef.USER_ROLE;
import static cc.flyflow.upms.entity.table.UserTableDef.USER;

/**
 * @className: UserApiImpl
 * @author: xiaoge
 * @date: 2025/9/22 15:50
 * @Version: 1.0
 * @description:
 */
@Component
public class UserApiImpl implements UserApi {

    @Resource
    private ILocalUserService localUserService;

    /**
     * 根据手机号和状态获取用户信息
     *
     * @param phone  用户id
     * @param status {@link StatusEnum}
     * @return 用户对象
     */
    @Override
    public LoginUserDto queryUserByPhoneAndStatus(String phone, Integer status) {

        User u = localUserService.getOne(QueryWrapper.create().eq(User::getPhone, phone)

                .eq(User::getStatus, StatusEnum.ENABLE.getValue()));
        if (u != null) {
            LoginUserDto loginUserDto = new LoginUserDto();
            loginUserDto.setId(u.getId());
            loginUserDto.setPasswordKey(u.getPasswordKey());

            return loginUserDto;
        }

        return null;
    }

    /**
     * 根据用户id和加密的密码判断用户是否存证
     *
     * @param userId
     * @param password
     * @return
     */
    @Override
    public boolean checkUserExistByIdAndPassword(String userId, String password) {
        return localUserService.exists(QueryWrapper.create()
                .eq(User::getPassword, password)
                .eq(User::getId, userId));
    }

    /**
     * 修改用户的手机号
     *
     * @param userId
     * @param phone
     */
    @Override
    public void updateUserPhone(String userId, String phone) {
        localUserService.updateChain()
                .set(User::getPhone, phone)
                .eq(User::getId, userId)
                .update();
    }

    /**
     * 获取用户信息
     *
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public UserDto getUser(String userId, String tenantId) {
        ILocalDeptUserService deptUserService = SpringUtil.getBean(ILocalDeptUserService.class);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        String currentTenantId = CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get());

        return TenantManager.withoutTenantCondition(() -> {

            User user = localUserService.getOne(QueryWrapper.create().eq(User::getId, userId).eq(User::getTenantId,
                    currentTenantId));


            if (user == null) {
                return null;
            }
            UserDto userDto = userConvert.toDto(user);
            userDto.setDeptIdList(deptUserService.queryDeptIdList(userId, currentTenantId));
            return userDto;
        });
    }

    /**
     * 获取用户角色id列表
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        ILocalUserRoleService userRoleService = SpringUtil.getBean(ILocalUserRoleService.class);

        List<UserRole> userRoleList = userRoleService.list(QueryWrapper.create().eq(UserRole::getUserId, userId));
        Set<String> roleIdSet = userRoleList.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
        return CollUtil.newArrayList(roleIdSet);
    }

    /**
     * 根据部门id集合和角色id集合 获取用户列表
     *
     * @param deptIdList  部门id集合
     * @param roleKeyList 角色key集合
     * @param postIdList
     * @param labelIdList
     * @return
     */
    @Override
    public List<UserPropertyDto> queryUserListByDeptIdListAndRoleIdList(List<String> deptIdList, List<String> roleKeyList, List<String> postIdList, List<List<String>> labelIdList) {


        QueryWrapper queryWrapper = QueryWrapper.create().select(USER.ID.as(UserPropertyDto::getUserId), USER.NAME.as(UserPropertyDto::getUserName))
                .from(USER.as("u"));
        if (CollUtil.isNotEmpty(deptIdList)) {
            queryWrapper.select(DEPT_USER.DEPT_ID.as(UserPropertyDto::getDeptId))
                    .innerJoin(DEPT_USER.as("du")).on(DEPT_USER.USER_ID.eq(USER.ID))
                    .where(DEPT_USER.DEPT_ID.in(deptIdList));
        }
        if (CollUtil.isNotEmpty(roleKeyList)) {

            queryWrapper.select(USER_ROLE.ROLE_ID.as(UserPropertyDto::getRoleId))
                    .innerJoin(USER_ROLE.as("ur")).on(USER_ROLE.USER_ID.eq(USER.ID))
                    .where(USER_ROLE.ROLE_ID.in(roleKeyList));
        }
        if (CollUtil.isNotEmpty(postIdList)) {

            queryWrapper.select(USER_POST
                            .POST_ID.as(UserPropertyDto::getPostId))
                    .innerJoin(USER_POST.as("up")).on(USER_POST.USER_ID.eq(USER.ID))
                    .where(USER_POST.POST_ID.in(postIdList));
        }
        if (CollUtil.isNotEmpty(labelIdList)) {
            Set<String> collect =
                    labelIdList.stream().map(w -> CharSequenceUtil.format("{}{}{}", w.get(0), StringPool.PIPE, w.get(1))).collect(Collectors.toSet());

            queryWrapper.select(USER_LABEL
                                    .LABEL_KEY.as(UserPropertyDto::getLabelId),
                            USER_LABEL
                                    .LABEL_GROUP_KEY.as(UserPropertyDto::getLabelGroupId)
                    )
                    .innerJoin(USER_LABEL.as("ul")).on(USER_LABEL.USER_ID.eq(USER.ID))
                    .where(USER_LABEL.QUERY_LABEL_KEY.in(collect));
        }
        return localUserService.listAs(queryWrapper, UserPropertyDto.class);
    }

    /**
     * 根据用户id获取权限id列表
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPermissionIdListByUserId(String userId) {
        List<String> roleIdList = this.loadRoleIdListByUserId(userId);
        if (CollUtil.isEmpty(roleIdList)) {
            return new ArrayList<>();
        }
        IRoleMenuService roleMenuService = SpringUtil.getBean(IRoleMenuService.class);
        Set<String> data = roleMenuService.listRolePerms(CollUtil.newHashSet(roleIdList)).getData();
        return CollUtil.newArrayList(data);
    }

    /**
     * 获取所有权限id列表
     *
     * @return
     */
    @Override
    public List<String> loadAllPermissionIdList() {

        IMenuTemplateService menuTemplateService = SpringUtil.getBean(IMenuTemplateService.class);
        List<MenuTemplate> list = TenantManager.withoutTenantCondition(() -> menuTemplateService.queryChain().eq(MenuTemplate::getType, MenuTypeEnum.BUTTON.getValue()).list());

        List<String> permList = list.stream().map(MenuTemplate::getPerm).toList();
        return CollUtil.newArrayList(permList);
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPostIdListByUserId(String userId) {
        ILocalUserPostService userPostService = SpringUtil.getBean(ILocalUserPostService.class);

        List<UserPost> userPostList = userPostService.list(QueryWrapper.create().eq(UserPost::getUserId, userId));
        Set<String> postIdSet = userPostList.stream().map(UserPost::getPostId).collect(Collectors.toSet());
        return CollUtil.newArrayList(postIdSet);
    }

    /**
     * 根据用户id查询所任部门主管的部门id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadDeptIdOfLeaderListByUserId(String userId) {
        ILocalDeptLeaderService bean = SpringUtil.getBean(ILocalDeptLeaderService.class);
        return bean.queryChain().select(DeptLeader::getDeptId).eq(DeptLeader::getUserId, userId).listAs(String.class);
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    @Override
    public List<List<String>> loadLabelIdListByUserId(String userId) {
        ILocalUserLabelService userLabelService = SpringUtil.getBean(ILocalUserLabelService.class);

        List<UserLabel> userLabelList = userLabelService.list(QueryWrapper.create().eq(UserLabel::getUserId, userId));
        List<List<String>> list = new ArrayList<>();
        for (UserLabel userLabel : userLabelList) {
            list.add(CollUtil.newArrayList(userLabel.getLabelGroupKey(), userLabel.getLabelKey()));
        }
        return list;
    }

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    @Override
    public List<String> getChildUserIdList(String userId) {

        List<User> list = localUserService.list(QueryWrapper.create().eq(User::getParentId, userId));
        return list.stream().map(w -> String.valueOf(w.getId())).toList();
    }

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @param tenantId
     * @return
     */
    @Override
    public Map<String, UserDto> batchGetUser(Set<String> userIdList, String tenantId) {
        if (CollUtil.isEmpty(userIdList)) {
            return new HashMap<>();
        }

        String currentTenantId = CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get());

        ILocalDeptUserService deptUserService = SpringUtil.getBean(ILocalDeptUserService.class);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        return TenantUtil.setAndReverse(currentTenantId, () -> {
            //查询数据库  key是用户id
            Map<String, List<String>> m = deptUserService.queryDeptIdList(CollUtil.newArrayList(userIdList));

            List<User> list = localUserService.list(QueryWrapper.create().in(User::getId, userIdList));

            Map<String, UserDto> map = new HashMap<>();

            for (User user : list) {
                UserDto userDto = userConvert.toDto(user);
                userDto.setDeptIdList(m.get(user.getId()));
                map.put(String.valueOf(user.getId()), userDto);
            }
            return map;
        });

    }

    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    @Override
    public List<UserDto> searchUser(String name, String deptId) {
        QueryChain<User> queryChain = localUserService.queryChain().select(USER.DEFAULT_COLUMNS).from(USER.as("u"));
        if (CharSequenceUtil.isNotBlank(deptId)) {
            queryChain.leftJoin(DEPT_USER).on(DEPT_USER.USER_ID.eq(USER.ID))
                    .where(DEPT_USER.DEPT_ID.eq(deptId));
        }
        if (CharSequenceUtil.isNotBlank(name)) {

            queryChain.and(USER.PINYIN.like(name).or(USER.PY.like(name)).or(USER.NAME.like(name)).or(USER.PHONE.like(name)));


        }

        List<User> userList = queryChain.list();
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        return userConvert.toDtoList(userList);
    }


}
