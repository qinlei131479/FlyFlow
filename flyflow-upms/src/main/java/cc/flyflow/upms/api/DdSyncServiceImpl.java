package cc.flyflow.upms.api;


import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.constants.YesNoEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDetailDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.sync.api.biz.DeptSyncEventApi;
import cc.flyflow.outer.api.sync.api.biz.RoleSyncEventApi;
import cc.flyflow.outer.api.sync.api.biz.UserSyncEventApi;
import cc.flyflow.outer.api.sync.api.third.DeptApi;
import cc.flyflow.outer.api.sync.api.third.UserApi;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.upms.dto.request.dept.CreateOrEditDeptParam;
import cc.flyflow.upms.entity.*;
import cc.flyflow.upms.service.*;
import cc.flyflow.upms.utils.PinYinUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.lock.LockTemplate;
import com.baomidou.lock.annotation.Lock4j;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/6/16 8:04
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.DD, matchIfMissing = false)
public class DdSyncServiceImpl implements DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    @Resource
    private UserApi userApi;
    @Resource
    private LockTemplate lockTemplate;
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


                DeptDto d1 = deptApi.queryDetail("1");
                deptDtoList.add(d1);


        String deptRootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        log.info("查询的所有部门：{}", JsonUtil.toJSONString(deptDtoList));
        for (DeptDto deptDto : deptDtoList) {

            String parentId = deptDto.getParentId();
            if (CharSequenceUtil.isBlank(parentId)) {
                parentId = deptRootId;
            }

            DeptDto d = deptApi.queryDetail(deptDto.getId());

            CreateOrEditDeptParam deptVO = new CreateOrEditDeptParam();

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

    public R<Object> syncUser(String phone) {

        String userIdByPhone = userApi.getUserIdByPhone(phone);
        if (CharSequenceUtil.isBlank(userIdByPhone)) {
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


        return R.success();
    }

    public void syncUser(List<String> allDeptIdList) {
        //同步下来的用户id
 

        for (String s1 : allDeptIdList) {
            List<UserDto> userDtoList = userApi.queryUserListByDept(s1);

            if (CollUtil.isEmpty(userDtoList)) {
                continue;
            }

            Set<String> collect = userDtoList.stream().map(UserDto::getId).collect(Collectors.toSet());
            List<User> dbUserList = localUserService.queryChain().select(User::getId).in(User::getId, collect).list();
            Set<String> idDbSet = dbUserList.stream().map(BaseEntity::getId).collect(Collectors.toSet());

            for (UserDto userDto : userDtoList) {
                String id = userDto.getId();
                if (idDbSet.contains(id)) {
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


            }
        }

 
    }

    /**
     * 同步所有的数据
     *
     * @return
     */
    public R<Object> syncAllData() {
        //同步部门信息


        List<DeptDto> deptDtoList = syncDept();


        List<String> allDeptIdList = deptDtoList.stream().map(DeptDto::getId).toList();
        for (String s : allDeptIdList) {
            syncUser(CollUtil.newArrayList(s));

        }

        return R.success();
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

    @Override
    public R<Object> createDept(String s, String s1, String s2) {
        Long count = localDeptService.count(QueryWrapper.create().eq(Dept::getId, s));
        if (count > 0) {
            return R.success();
        }

        CreateOrEditDeptParam deptVO = new CreateOrEditDeptParam();

        deptVO.setName(s1);
        deptVO.setParentId(s2);
        deptVO.setStatus(StatusEnum.ENABLE.getValue());
        deptVO.setSort(1);
        deptVO.setId(s);


        localDeptService.create(deptVO);

        return R.success();
    }

    @Override
    public R<Object> deleteDept(String deptId) {
        localDeptService.remove(QueryWrapper.create().eq(Dept::getId,
                deptId));

        localDeptUserService.remove(QueryWrapper.create().eq(DeptUser::getDeptId, deptId));
        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getDeptId, deptId));
        return R.success();
    }

    @Override
    public R<Object> modifyDept(String deptId, List<String> list, String name, String parentid) {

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
    public R<Object> createRole(String s, String s1) {


        return R.success();
    }

    @Override
    public R<Object> createRole(String roleId, String roleName, String userId) {
        return null;
    }

    @Override
    public R<Object> deleteRole(String roleId, String userId) {
        return null;
    }

    @Override
    public R<Object> modifyRole(String s, String s1) {

        localRoleService.updateChain().set(Role::getName, s1).eq(Role::getKey, s).update();

        return R.success();
    }

    @Override
    public R<Object> deleteRole(String s) {
        localRoleService.remove(QueryWrapper.create().eq(Role::getKey, s));
        localUserRoleService.remove(QueryWrapper.create().eq(UserRole::getRoleId, s));


        return R.success();
    }

    @Lock4j(name = "syncUser", keys = "#userId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R<Object> createUser(String userId) {


            //删除
            long count = localUserService.count(QueryWrapper.create().eq(User::getId, userId));
            if (count > 0) {
                return R.success();
            }


        UserDto userDto = userApi.queryDetail(userId);
        log.info("新增用户信息：{}", JsonUtil.toJSONString(userDto));


        List<String> deptIdList = userDto.getDeptIdList();


        String avatar = userDto.getAvatarUrl();

        saveUserToDb(userDto.getStatus(), userDto.getName(), userId, userDto.getPhone(), userDto.getParentId(), avatar);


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
    public R<Object> deleteUser(String userId) {
        localUserService.updateChain().eq(User::getId, userId).set(User::getStatus,
                StatusEnum.DISABLE.getValue()).update();


        return R.success();
    }

    @Transactional
    @Lock4j(name = "syncUser", keys = "#userId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R<Object> modifyUser(String userId) {

        if (true) {
            return R.success();
        }

        String corpId = TenantUtil.get();

        UserDetailDto userDto = userApi.queryDetail(userId);
        List<String> deptIdList = userDto.getDeptIdList();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        if (user == null) {
            saveUserToDb(userDto.getStatus(), userDto.getName(), userId, userDto.getPhone(), userDto.getParentId(), userDto.getAvatarUrl());


        } else {
            String managerUserId = userDto.getParentId();


            localUserService.updateChain()
                    .set(User::getStatus, userDto.getStatus(), userDto.getStatus() != null)
                    .set(User::getName, userDto.getName())
                    .set(User::getDdAccount, YesNoEnum.YES.getValue())
                    .set(User::getPy, PinYinUtil.getFirstPinYin(userDto.getName()))
                    .set(User::getPinyin, PinYinUtil.getAllPinyin(userDto.getName()))
                    .set(User::getPhone, userDto.getPhone())
                    .set(User::getParentId, managerUserId)
                    .eq(User::getId, userId)
                    .update();
        }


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
    public R<Object> changeUserDept(String userId, List<String> list) {
        if (true) {
            return R.success();
        }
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
    public R<Object> changeUserRole(String userId, List<String> list) {


        return R.success();
    }
}
