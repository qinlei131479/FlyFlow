package cc.flyflow.biz.api;


import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDetailDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.sync.api.biz.DeptSyncEventApi;
import cc.flyflow.common.sync.api.biz.RoleSyncEventApi;
import cc.flyflow.common.sync.api.biz.UserSyncEventApi;
import cc.flyflow.common.sync.api.third.DeptApi;
import cc.flyflow.common.sync.api.third.UserApi;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.lock.LockTemplate;
import com.baomidou.lock.annotation.Lock4j;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:04
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.DD, matchIfMissing = false)
public class DdSyncServiceImpl implements DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    private List<DeptDto> listDept(String deptId) {
        List<DeptDto> temp = new ArrayList<>();
        List<DeptDto> deptDtoList = deptApi.queryDeptList(deptId);
        temp.addAll(deptDtoList);
        for (DeptDto deptDto : deptDtoList) {
            List<DeptDto> list = listDept(deptDto.getId());
            temp.addAll(list);
        }
        return temp;
    }

    public List<DeptDto> syncDept() {
        localDeptService.remove(QueryWrapper.create());
        deptLeaderService.remove(QueryWrapper.create());


        //递归查询所有的部门
        List<DeptDto> deptDtoList = listDept("1");

        {


            {
                DeptDto d = deptApi.queryDetail("1");
                deptDtoList.add(d);

            }
        }

        String deptRootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        log.info("查询的所有部门：{}", JsonUtil.toJSONString(deptDtoList));
        for (DeptDto deptDto : deptDtoList) {

            String parentId = deptDto.getParentId();
            if (StrUtil.isBlank(parentId)) {
                parentId = deptRootId;
            }

            DeptDto d = deptApi.queryDetail(deptDto.getId());

            DeptVO deptVO = new DeptVO();

            deptVO.setName(d.getName());
            deptVO.setParentId(parentId);
            deptVO.setStatus(deptDto.getStatus());
            deptVO.setSort(1);
            deptVO.setId(deptDto.getId());


            localDeptService.create(deptVO);

            //部门主管
            List<String> leaderUserIdList = d.getLeaderUserIdList();
            for (String s : leaderUserIdList) {
                DeptLeader entity = new DeptLeader();
                entity.setUserId(s);
                entity.setDeptId(deptDto.getId());
                deptLeaderService.save(entity);
            }

        }

        return deptDtoList;
    }

    public R syncUser(String phone) {

        UserApi userApi = SpringUtil.getBean(UserApi.class);
        String userIdByPhone = userApi.getUserIdByPhone(phone);
        if (StrUtil.isBlank(userIdByPhone)) {
            return R.fail("根据手机号未查询到用户");
        }

        User one = localUserService.getOne(QueryWrapper.create().eq(User::getId, userIdByPhone));
        if (one != null) {
            return R.fail("当前用户已存在了，无需同步");
        }

        UserDetailDto userDetailDto = userApi.queryDetail(userIdByPhone);
        if (userDetailDto == null) {
            return R.fail("未查询到用户详细数据");

        }


        List<String> deptIdList = userDetailDto.getDeptIdList();

        for (String s : deptIdList) {
            DeptUser entity = new DeptUser();
            entity.setUserId(userIdByPhone);
            entity.setDeptId(s);
            localDeptUserService.save(entity);
        }


        saveUserToDb(userDetailDto.getStatus(), userDetailDto.getName(), userIdByPhone,
                userDetailDto.getPhone(), userDetailDto.getParentId(), userDetailDto.getAvatarUrl()
        );
        //判断是否有角色 没有角色添加ROOT
//        long count = localUserRoleService.queryChain().eq(UserRole::getUserId, userIdByPhone).count();
//        if (count <= 0) {
//            UserRole userRole = new UserRole();
//            userRole.setUserId(userIdByPhone);
//            userRole.setRoleId(ROOT_ROLE);
//            localUserRoleService.save(userRole);
//        }


        return R.success();
    }

    public void syncUser(List<String> allDeptIdList) {
        //同步下来的用户id
        Set<String> userIdSet = new HashSet<>();


        for (String s1 : allDeptIdList) {
            List<UserDto> userDtoList = userApi.queryUserListByDept(s1);

            if(CollUtil.isEmpty(userDtoList)){
                continue;
            }

            Set<String> collect = userDtoList.stream().map(UserDto::getId).collect(Collectors.toSet());
            userIdSet.addAll(collect);
            List<User> dbUserList = localUserService.queryChain().select(User::getId).in(User::getId, collect).list();
            Set<String> idDbSet = dbUserList.stream().map(BaseEntity::getId).collect(Collectors.toSet());

            for (UserDto userDto : userDtoList) {
                String id = userDto.getId();
                if(idDbSet.contains(id)){
                    //数据库存在了
                    continue;
                }
                DeptUser entity = new DeptUser();
                entity.setUserId(id);
                entity.setDeptId(s1);
                localDeptUserService.save(entity);


                UserDetailDto userDetailDto = userApi.queryDetail(id);
                saveUserToDb(userDetailDto.getStatus(), userDetailDto.getName(), id,
                        userDetailDto.getPhone(), userDetailDto.getParentId(), userDetailDto.getAvatarUrl()
                );

                //判断是否有角色 没有角色添加ROOT
//                long count = localUserRoleService.queryChain().eq(UserRole::getUserId, id).count();
//                if (count <= 0) {
//                    UserRole userRole = new UserRole();
//                    userRole.setUserId(id);
//                    userRole.setRoleId(ROOT_ROLE);
//                    localUserRoleService.save(userRole);
//                }

            }
        }

        //将企微里不存在的数据 本地存在的修改状态失效
        if(CollUtil.isNotEmpty(userIdSet)) {
            localUserService.updateChain()
                    .set(User::getStatus, StatusEnum.DISABLE.getValue())
                    .notIn(User::getId, userIdSet)
                    .update();
        }
    }

    /**
     * 同步所有的数据
     *
     * @return
     */
    public R syncAllData() {
        //同步部门信息


        List<DeptDto> deptDtoList = syncDept();


        List<String> allDeptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
        syncUser(allDeptIdList);


        //同步角色信息

//        localRoleService.lambdaUpdate().remove();
//        localUserRoleService.lambdaUpdate().remove();
//        List<RoleDto> roleDtos = roleApi.queryAllRole();
//        for (RoleDto roleDto : roleDtos) {
//            Role r = new Role();
//            r.setKey(roleDto.getId());
//            r.setStatus(StatusEnum.ENABLE.getValue());
//            r.setName(roleDto.getName());
//            localRoleService.save(r);
//
//            //角色下的用户
//
//            List<String> userIdList = roleApi.queryUserIdListByRoleId(roleDto.getId());
//
//            for (String s : userIdList) {
//                //保存超管角色的用户
//                UserRole entity = new UserRole();
//                entity.setRoleId(r.getKey());
//                entity.setUserId(s);
//                localUserRoleService.save(entity);
//            }
//
//        }

        return R.success();
    }


    @Resource
    private UserApi userApi;
    @Resource
    private LockTemplate lockTemplate;

    /**
     * 根据部门id同步搜易的用户
     *
     * @param deptId
     */
    private void syncUserByDeptId(long deptId) {
        List<UserDto> tempList = userApi.queryUserListByDept(String.valueOf(deptId));

        for (UserDto userDto : tempList) {

            String userid = userDto.getId();

            //保存用户部门关系

            {

                DeptUser entity = new DeptUser();
                entity.setUserId(userid);
                entity.setDeptId(String.valueOf(deptId));


                localDeptUserService.save(entity);

            }


            User dbUser = localUserService.getById(userid);
            if (dbUser != null) {
                continue;
            }

            UserDto u = userApi.queryDetail(userid);

//            cc.flyflow.dingtalk.dto.UserDto u = userRequestService.queryUserDetail(userid, TenantUtil.get());


//处理扩展字段
            // userFieldDataService.handle(u, tenantId);


            String avatar = userDto.getAvatarUrl();

            saveUserToDb(u.getStatus(), userDto.getName(), userid, u.getPhone(), u.getParentId(), avatar);


        }
    }

    private void saveUserToDb(Integer status, String userDtoName, String userid, String mobile, String parentUserId,
                              String avatar) {


        User entity = new User();
        entity.setId(userid);
        entity.setName(userDtoName);
        entity.setParentId(parentUserId);

        entity.setPy(PinYinUtil.getFirstPinYin(userDtoName));
        entity.setPinyin(PinYinUtil.getAllPinyin(userDtoName));
        entity.setAvatarUrl(avatar);


        //根据配置项是否同步存储手机号

        entity.setPhone(mobile);

        entity.setStatus(status);

        entity.setDdAccount(YesNoEnum.YES.getValue());

        localUserService.save(entity);
    }


    @Resource
    private ILocalRoleService localRoleService;


    @Resource
    private ILocalUserRoleService localUserRoleService;


    @Resource
    private ILocalDeptService localDeptService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private ILocalDeptUserService localDeptUserService;

    @Resource
    private ILocalUserService localUserService;


    @Resource
    private DeptApi deptApi;

    /**
     * 循环查询子级
     *
     * @param deptId
     * @return
     */
    private List<DeptDto> list(String deptId, String tenantId) {
        List<DeptDto> temp = new ArrayList<>();

//        List<DeptDto> deptDtoList = deptRequestService.queryDeptList(deptId, tenantId);
        List<DeptDto> deptDtoList = deptApi.queryDeptList(deptId);
        for (DeptDto deptDto : deptDtoList) {
            deptDto.setStatus(StatusEnum.ENABLE.getValue());
        }
        temp.addAll(deptDtoList);
        for (DeptDto deptDto : deptDtoList) {
            List<DeptDto> list = list((deptDto.getId()), tenantId);
            temp.addAll(list);
        }
        return temp;
    }

    @Override
    public R createDept(String s, String s1, String s2) {
        Long count = localDeptService.count(QueryWrapper.create().eq(Dept::getId, s));
        if (count > 0) {
            return R.success();
        }

        DeptVO deptVO = new DeptVO();

        deptVO.setName(s1);
        deptVO.setParentId(s2);
        deptVO.setStatus(StatusEnum.ENABLE.getValue());
        deptVO.setSort(1);
        deptVO.setId(s);


        localDeptService.create(deptVO);

        return R.success();
    }

    @Override
    public R deleteDept(String deptId) {
        localDeptService.remove(QueryWrapper.create().eq(Dept::getId,
                deptId));

        localDeptUserService.remove(QueryWrapper.create().eq(DeptUser::getDeptId, deptId));
        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getDeptId, deptId));
        return R.success();
    }

    @Override
    public R modifyDept(String deptId, List<String> list, String name, String parentid) {

        Dept dept = localDeptService.getOne(QueryWrapper.create().eq(Dept::getId, deptId));
        dept.setName(name);
        dept.setId(deptId);
        dept.setStatus(StatusEnum.ENABLE.getValue());
        dept.setParentId(parentid);
        localDeptService.updateById(dept);

        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getDeptId, deptId));

        if (CollUtil.isNotEmpty(list)) {
            for (String s : list) {
                DeptLeader deptLeader = new DeptLeader();
                deptLeader.setUserId(s);
                deptLeader.setDeptId(deptId);
                deptLeaderService.save(deptLeader);

            }
        }
        return R.success();
    }

    @Override
    public R createRole(String s, String s1) {
//        Role role = new Role();
//        role.setKey(s);
//        role.setName(s1);
//        role.setStatus(StatusEnum.ENABLE.getValue());
//
//        localRoleService.save(role);

        return R.success();
    }

    @Override
    public R createRole(String roleId, String roleName, String userId) {
        return null;
    }

    @Override
    public R deleteRole(String roleId, String userId) {
        return null;
    }

    @Override
    public R modifyRole(String s, String s1) {

        localRoleService.updateChain().set(Role::getName, s1).eq(Role::getKey, s).update();

        return R.success();
    }

    @Override
    public R deleteRole(String s) {
        localRoleService.remove(QueryWrapper.create().eq(Role::getKey, s));
        localUserRoleService.remove(QueryWrapper.create().eq(UserRole::getRoleId, s));


        return R.success();
    }

    @Lock4j(name = "syncUser", keys = "#userId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R createUser(String userId) {

        {
            //删除
            localUserService.remove(QueryWrapper.create().eq(User::getId, userId));
            localDeptUserService.remove(QueryWrapper.create().eq(DeptUser::getUserId, userId));

        }

        String tenantId = TenantUtil.get();
//        UserDto userDto = userRequestService.queryUserDetail(userId, tenantId);
        UserDto userDto = userApi.queryDetail(userId);
        log.info("新增用户信息：{}", JsonUtil.toJSONString(userDto));


        //处理扩展字段
//        userFieldDataService.handle(userDto, corpId);

        List<String> deptIdList = userDto.getDeptIdList();


        String avatar = userDto.getAvatarUrl();

        saveUserToDb(userDto.getStatus(), userDto.getName(), userId, userDto.getPhone(), userDto.getParentId(), avatar);

//        saveUserToDb(userDto.getActive(), userDto.getName(), userId, userDto.getMobile(), userDto.getManagerUserId(), avatar);


        //保存部门用户

        for (String deptId : deptIdList) {
            DeptUser entity = new DeptUser();
            entity.setUserId(userId);
            entity.setDeptId(String.valueOf(deptId));
            localDeptUserService.save(entity);
        }

        return R.success();
    }

    @Override
    public R deleteUser(String userId) {
        localUserService.updateChain().eq(User::getId, userId).set(User::getStatus,
                StatusEnum.DISABLE.getValue()).update();
//        localDeptUserService.lambdaUpdate().eq(DeptUser::getUserId, userId).remove();
        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getUserId, userId));
        localUserRoleService.remove(QueryWrapper.create().eq(UserRole::getUserId, userId));
//        locfe.lambdaUpdate().eq(UserFieldData::getUserId, userId).remove();

        return R.success();
    }

    @Transactional
    @Lock4j(name = "syncUser", keys = "#userId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R modifyUser(String userId) {

        String corpId = TenantUtil.get();

        UserDetailDto userDto = userApi.queryDetail(userId);
        List<String> deptIdList = userDto.getDeptIdList();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        if (user == null) {
            saveUserToDb(userDto.getStatus(), userDto.getName(), userId, userDto.getPhone(), userDto.getParentId(), userDto.getAvatarUrl());

            //判断是否有角色 没有角色添加ROOT
//            long count = localUserRoleService.queryChain().eq(UserRole::getUserId, userId).count();
//            if (count <= 0) {
//                UserRole userRole = new UserRole();
//                userRole.setUserId(userId);
//                userRole.setRoleId(ROOT_ROLE);
//                localUserRoleService.save(userRole);
//            }


        } else {
            String managerUserId = userDto.getParentId();


            localUserService.updateChain()
                    .set(User::getStatus, userDto.getStatus(), userDto.getStatus() != null)
                    .set(User::getName, userDto.getName())
                    .set(User::getDdAccount, YesNoEnum.YES.getValue())
                    .set(User::getPy, PinYinUtil.getFirstPinYin(userDto.getName()))
                    .set(User::getPinyin, PinYinUtil.getAllPinyin(userDto.getName()))
// TODO  不同步手机号               .set(User::getPhone, userDto.getPhone())
                    .set(User::getParentId, managerUserId)
                    .eq(User::getId, userId)
                    .update();
        }

//处理扩展字段
//        userFieldDataService.handle(userDto, corpId);


        //处理部门
        localDeptUserService

                .remove(QueryWrapper.create().eq(DeptUser::getUserId, userId)
                        .eq(DeptUser::getTenantId, corpId));
        deptLeaderService

                .remove(QueryWrapper.create().eq(DeptLeader::getUserId, userId)
                        .eq(DeptLeader::getTenantId, corpId));


        if (CollUtil.isNotEmpty(deptIdList)) {
            for (String l : deptIdList) {
                DeptUser deptUser = new DeptUser();
                deptUser.setUserId(userId);
                deptUser.setDeptId(String.valueOf(l));
                deptUser.setTenantId(corpId);

                localDeptUserService.save(deptUser);


            }


        }
        List<String> isLeaderDeptIdList = userDto.getIsLeaderDeptIdList();

        for (String s : isLeaderDeptIdList) {

            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setUserId(userId);
            deptLeader.setDeptId(s);
            deptLeader.setTenantId(corpId);
            deptLeaderService.save(deptLeader);

        }

        return R.success();
    }

    @Override
    public R changeUserDept(String userId, List<String> list) {

        localDeptUserService.remove(QueryWrapper.create().eq(DeptUser::getUserId, userId));


        //保存部门用户

        for (Object deptId : list) {
            DeptUser entity = new DeptUser();
            entity.setUserId(userId);
            entity.setDeptId(String.valueOf(deptId));
            localDeptUserService.save(entity);
        }


        return R.success();
    }

    @Override
    public R changeUserRole(String userId, List<String> list) {

        //处理角色
//        localUserRoleService.lambdaUpdate()
//                .eq(UserRole::getUserId, userId)
//                .remove();
//
//        for (String roleId : list) {
//            UserRole userRole = new UserRole();
//            userRole.setUserId(userId);
//            userRole.setRoleId(roleId);
//            localUserRoleService.save(userRole);
//        }

        return R.success();
    }
}
