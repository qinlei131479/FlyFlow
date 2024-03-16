package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.service.*;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.*;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LocalApi implements ApiStrategy, InitializingBean {

    @Resource
    private ICombinationGroupService combinationGroupService;

    @Resource
    private IUserRoleService userRoleService;

    @Resource
    private IUserFieldService userFieldService;
    @Resource
    private IUserFieldDataService userFieldDataService;

    @Resource
    private IDeptLeaderService deptLeaderService;

    @Resource
    private IRoleService roleService;
    @Resource
    private IDeptService deptService;
    @Resource
    private IUserService userService;

    /**
     * 根据角色id集合获取拥有该角色的用户id集合
     *
     * @param roleIdList 角色id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByRoleIdList(List<String> roleIdList) {
        List<UserRole> userRoleList = userRoleService.lambdaQuery().in(UserRole::getRoleId, roleIdList).list();
        Set<String> userIdSet = userRoleList.stream().map(UserRole::getUserId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(userIdSet)) {
            return new ArrayList<>();
        }
        List<User> userList = userService.lambdaQuery().in(User::getId, userIdSet)
                .eq(User::getStatus, StatusEnum.ENABLE.getValue())
                .list();
        return userList.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
    }

    /**
     * 查询用户列表
     *
     * @param userQueryDto
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryUserList(UserQueryDto userQueryDto) {
        return userService.queryLocalList(userQueryDto);
    }

    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public List<String> queryUserIdListByRoleIdListAndDeptIdList(UserQueryDto userQueryDto) {
        R<List<String>> listR = combinationGroupService.queryUserListByDeptIdListAndRoleIdList(userQueryDto.getDepIdList(),
                userQueryDto.getRoleIdList());
        return listR.getData();
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        List<UserRole> userRoleList = userRoleService.lambdaQuery().eq(UserRole::getUserId, userId).list();
        Set<String> roleIdSet = userRoleList.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
        return CollUtil.newArrayList(roleIdSet);
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        List<Role> roleList = roleService.lambdaQuery().list();
        return BeanUtil.copyToList(roleList, RoleDto.class);
    }

    /**
     * 根据部门id集合获取该部门下的用户id集合
     * 注意：直属部门，不包括子级及以下部门
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByDeptIdList(List<String> deptIdList) {
        if (CollUtil.isEmpty(deptIdList)) {
            return new ArrayList<>();
        }
        List<User> userList = userService.lambdaQuery().in(User::getDeptId, deptIdList).list();
        return userList.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
    }

    /**
     * 获取所有的部门
     *
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        List<Dept> deptList = deptService.lambdaQuery()
                .eq(parentDeptId != null, Dept::getParentId, parentDeptId)
                .list();
        List<DeptDto> deptDtoList = new ArrayList<>();
        for (Dept dept : deptList) {
            DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
            deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(dept.getId())));
            deptDtoList.add(deptDto);
        }

        return deptDtoList;
    }

    /**
     * 根据部门获取部门下的用户集合
     *
     * @param deptId 部门id
     * @return
     */
    @Override
    public List<UserDto> loadUserByDept(String deptId) {
        List<User> userList = userService.lambdaQuery()
                .eq(User::getDeptId, deptId)
                .list();
        return BeanUtil.copyToList(userList, UserDto.class);
    }



    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @return
     */
    @Override
    public UserDto getUser(String userId) {
        User user = userService.getById(userId);
        return BeanUtil.copyProperties(user, UserDto.class);
    }

    /**
     * 获取部门数据
     *
     * @param deptId
     * @return
     */
    @Override
    public DeptDto getDept(String deptId) {
        Dept dept = deptService.getById(deptId);
        DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
        deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(deptId));

        return deptDto;
    }

    @Override
    public List<UserDto> searchUser(String name) {
        List<User> userList = userService.lambdaQuery().and(k ->
                k.like(User::getPinyin, name)
                        .or(w -> w.like(User::getPy, name))
                        .or(w -> w.like(User::getName, name))
        ).list();

        return BeanUtil.copyToList(userList, UserDto.class);
    }

    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {
        Object loginIdByToken = StpUtil.getLoginIdByToken(token);
        return loginIdByToken == null ? null : loginIdByToken.toString();
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        List<UserField> list = userFieldService.lambdaQuery().list();
        return BeanUtil.copyToList(list, UserFieldDto.class);
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        List<UserFieldData> userFieldDataList = userFieldDataService.lambdaQuery().eq(UserFieldData::getUserId, userId).list();
        Map<String, String> collect = userFieldDataList.stream().collect(Collectors.toMap(w -> w.getKey(), w -> w.getData()));
        return collect;
    }



    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {

    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        return LoginUrlDto.builder().innerUrl(true).url("/aplogin").build();
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(String url) {
        return new HashMap<>();
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("local");
    }
}
