package cc.flyflow.biz.api;


import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.sync.api.biz.DeptSyncEventApi;
import cc.flyflow.common.sync.api.biz.RoleSyncEventApi;
import cc.flyflow.common.sync.api.biz.TenantSyncEventApi;
import cc.flyflow.common.sync.api.biz.UserSyncEventApi;
import cc.flyflow.common.sync.api.third.DeptApi;
import cc.flyflow.common.sync.api.third.RoleApi;
import cc.flyflow.common.sync.api.third.UserApi;
import cc.flyflow.common.utils.AvatarUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:04
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.DD_SASS, matchIfMissing = false)
public class DdSassSyncServiceImpl implements TenantSyncEventApi, DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    @Transactional
    @Override
    public R auth(String tenantId,String tenantName,String adminId,Object params) {

        TenantUtil.put(tenantId);
        try {
//            OrgSuiteAuthDto.AuthCorpInfoDTO authCorpInfo = orgSuiteAuthDto.getAuthCorpInfo();
//            OrgSuiteAuthDto.AuthUserInfoDTO authUserInfo = orgSuiteAuthDto.getAuthUserInfo();
//

            //先删除旧的数据
            cancelAuth(tenantId);
            //创建租户
            Tenant tenant = new Tenant();
            tenant.setName(tenantName);
            tenant.setAdminId(adminId);
            tenant.setAdminName("");
            tenant.setStatus(StatusEnum.ENABLE.getValue());
            tenant.setAdminPhone("");
            tenant.setTenantId(tenantId);


            localTenantService.save(tenant);



            //创建部门

            {

                List<DeptDto> temp = new ArrayList<>();

                List<DeptDto> deptDtoList = deptApi.queryDeptList(null);
                for (DeptDto deptDto : deptDtoList) {
                    deptDto.setStatus(StatusEnum.ENABLE.getValue());
                }
                temp.addAll(deptDtoList);


                for (DeptDto deptDto : deptDtoList) {
                    List<DeptDto> list = list((deptDto.getId()), tenantId);
                    temp.addAll(list);
                }

                String deptRootId = ApiStrategyFactory.getStrategy().getDeptRootId();

                String pid = deptDtoList.get(0).getParentId();
                DeptDto queryDeptDetailDto = deptApi.queryDetail(pid);
//                QueryDeptDetailDto queryDeptDetailDto = deptRequestService.queryDetail(Long.parseLong(pid),
//                        tenantId);
                DeptDto dto = DeptDto.builder().id(String.valueOf(queryDeptDetailDto.getId()))
                        .name(queryDeptDetailDto.getName()).parentId(deptRootId).status(StatusEnum.ENABLE.getValue()).build();
                temp.add(dto);


                for (DeptDto deptDto : temp) {

                    String parentId = deptDto.getParentId();
                    if (StrUtil.isBlank(parentId)) {
                        parentId = deptRootId;
                    }


                    DeptVO deptVO = new DeptVO();

                    deptVO.setName(deptDto.getName());
                    deptVO.setParentId(parentId);
                    deptVO.setStatus(deptDto.getStatus());
                    deptVO.setSort(1);
                    deptVO.setId(deptDto.getId());


                    localDeptService.create(deptVO);

                    //获取部门主管

                    DeptDto queryDetail = deptApi.queryDetail(deptDto.getId());

//                    QueryDeptDetailDto queryDetail = deptRequestService.queryDetail(Long.parseLong(deptDto.getId()), tenantId);
                    if (queryDetail != null) {
                        List<String> leaderUserIdList = queryDetail.getLeaderUserIdList();
                        if (CollUtil.isNotEmpty(leaderUserIdList)) {
                            for (String s : leaderUserIdList) {
                                DeptLeader entity = new DeptLeader();
                                entity.setUserId(s);
                                entity.setDeptId(deptDto.getId());
                                deptLeaderService.save(entity);
                            }
                        }
                    }

                    //获取用户
                    syncUserByDeptId(Long.parseLong(deptDto.getId()));


                }

            }


            //创建角色

            syncRole();

            //超管角色
            initRootUser(adminId);
            //菜单
            tenantBizService.syncMenuToTenant();

        } finally {
            TenantUtil.clear();
        }

        return R.success();
    }

    /**
     * 初始化超管角色
     *
     * @param userId
     */
    private void initRootUser(String userId) {
        //创建超管角色
        cc.flyflow.biz.entity.Role r = new cc.flyflow.biz.entity.Role();
        r.setKey(FlyFlowConstant.Organization.ROOT_ROLE);
        r.setStatus(StatusEnum.ENABLE.getValue());
        r.setName("超级管理员");
        localRoleService.save(r);


        //保存超管角色的用户
        UserRole entity = new UserRole();
        entity.setRoleId(r.getKey());
        entity.setUserId(userId);
        localUserRoleService.save(entity);
    }

    @Resource
    private RoleApi roleApi;

    private void syncRole() {


        List<RoleDto> roleDtoList = roleApi.queryAllRole();

        for (RoleDto roleDto : roleDtoList) {
            cc.flyflow.biz.entity.Role r = new cc.flyflow.biz.entity.Role();
            r.setStatus(StatusEnum.ENABLE.getValue());
            r.setName(roleDto.getName());
            r.setKey(roleDto.getId());
            localRoleService.save(r);


            //查询角色下的用户

            List<String> userIdList = roleApi.queryUserIdListByRoleId(r.getKey());

            for (String s : userIdList) {
                UserRole entity = new UserRole();
                entity.setRoleId(r.getId());
                entity.setUserId(s);
                localUserRoleService.save(entity);
            }

        }
    }


    @Resource
    private UserApi userApi;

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

                cc.flyflow.biz.entity.DeptUser entity = new cc.flyflow.biz.entity.DeptUser();
                entity.setUserId(userid);
                entity.setDeptId(String.valueOf(deptId));


                localDeptUserService.save(entity);

            }


            cc.flyflow.biz.entity.User dbUser = localUserService.getById(userid);
            if (dbUser != null) {
                continue;
            }

            UserDto u = userApi.queryDetail(userid);

//            cc.flyflow.dingtalk.dto.UserDto u = userRequestService.queryUserDetail(userid, TenantUtil.get());


//处理扩展字段
            // userFieldDataService.handle(u, tenantId);


            String avatar = userDto.getAvatarUrl();
            if (StrUtil.isBlank(avatar)) {
                File file = AvatarUtil.generateImg(userDto.getName());
                avatar = fileService.save(FileUtil.readBytes(file), file.getName()).getData();
                file.delete();
            }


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
        entity.setPassword(IdUtil.fastSimpleUUID());
        entity.setPhone(mobile);
        entity.setStatus(status);
//        entity.setStatus(active ? StatusEnum.ENABLE.getValue() : StatusEnum.DISABLE.getValue());


        localUserService.save(entity);
    }


    @Override
    public R cancelAuth(String s) {
        log.info("钉钉取消授权信息:{}", s);
        //删除租户
        localTenantService.lambdaUpdate().eq(Tenant::getTenantId, s).remove();

        //清理组织架构
        Map<String, ITenantClearService> tenantClearServiceMap = SpringUtil.getBeansOfType(ITenantClearService.class);
        for (Map.Entry<String, ITenantClearService> entry : tenantClearServiceMap.entrySet()) {
            entry.getValue().clearTenant();
        }

        //删除流程
//        List<ProcessMain> processMainList = processMainService.lambdaQuery().list();
//        for (ProcessMain processMain : processMainList) {
//            combinationGroupService.clear(processMain.getUniqueId());
//        }
        return R.success();

    }

    @Resource
    private ILocalTenantService localTenantService;
    @Resource
    private ITenantBizService tenantBizService;


    @Resource
    private IProcessMainService processMainService;

    @Resource
    private ILocalRoleService localRoleService;


    @Resource
    private ILocalUserRoleService localUserRoleService;


    @Resource
    private ICombinationGroupService combinationGroupService;



    @Resource
    private ILocalDeptService localDeptService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private ILocalDeptUserService localDeptUserService;

    @Resource
    private ILocalUserService localUserService;

    @Resource
    private IFileService fileService;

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
        Long count = localDeptService.lambdaQuery().eq(cc.flyflow.biz.entity.Dept::getId, s).count();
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
        localDeptService.lambdaUpdate().eq(Dept::getId,
                deptId).remove();

        localDeptUserService.lambdaUpdate().eq(DeptUser::getDeptId, deptId).remove();
        deptLeaderService.lambdaUpdate().eq(DeptLeader::getDeptId, deptId).remove();
        return R.success();
    }

    @Override
    public R modifyDept(String deptId, List<String> list, String name, String parentid) {

        Dept dept = localDeptService.lambdaQuery().eq(Dept::getId, deptId).one();


        dept.setName(name);
        dept.setId(deptId);
        dept.setStatus(StatusEnum.ENABLE.getValue());
        dept.setParentId(parentid);

        localDeptService.updateById(dept);

        deptLeaderService.lambdaUpdate().eq(DeptLeader::getDeptId, deptId).remove();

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
        Role role = new Role();
        role.setKey(s);
        role.setName(s1);
        role.setStatus(StatusEnum.ENABLE.getValue());

        localRoleService.save(role);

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

        localRoleService.lambdaUpdate().set(Role::getName, s1).eq(Role::getKey, s).update(new Role());

        return R.success();
    }

    @Override
    public R deleteRole(String s) {
        localRoleService.lambdaUpdate().eq(Role::getKey, s).remove();
        localUserRoleService.lambdaUpdate().eq(UserRole::getRoleId, s).remove();


        return R.success();
    }

    @Override
    public R createUser(String userId) {

        {
            //删除
            localUserService.lambdaUpdate().eq(User::getId, userId).remove();

        }

        String tenantId = TenantUtil.get();
//        UserDto userDto = userRequestService.queryUserDetail(userId, tenantId);
        UserDto userDto = userApi.queryDetail(userId);
        log.info("新增用户信息：{}", userDto);


        //处理扩展字段
//        userFieldDataService.handle(userDto, corpId);

        List<String> deptIdList = userDto.getDeptIdList();


        String avatar = userDto.getAvatarUrl();
        if (StrUtil.isBlank(avatar)) {
            File file = AvatarUtil.generateImg(userDto.getName());
            avatar = fileService.save(FileUtil.readBytes(file), file.getName()).getData();
            file.delete();
        }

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
        localUserService.lambdaUpdate().eq(User::getId, userId).set(User::getStatus,
                StatusEnum.DISABLE.getValue()).update(new User());
        localDeptUserService.lambdaUpdate().eq(DeptUser::getUserId, userId).remove();
        deptLeaderService.lambdaUpdate().eq(DeptLeader::getUserId, userId).remove();
        localUserRoleService.lambdaUpdate().eq(UserRole::getUserId, userId).remove();
//        locfe.lambdaUpdate().eq(UserFieldData::getUserId, userId).remove();

        return R.success();
    }

    @Override
    public R modifyUser(String userId) {

        String corpId = TenantUtil.get();

//        UserDto userDto = userRequestService.queryUserDetail(userId, corpId);
        UserDetailDto userDto = userApi.queryDetail(userId);


//处理扩展字段
//        userFieldDataService.handle(userDto, corpId);

        String managerUserId = userDto.getParentId();

        List<String> deptIdList = userDto.getDeptIdList();

        localUserService.lambdaUpdate()
                .set(User::getName, userDto.getName())
                .set(User::getPy, PinYinUtil.getFirstPinYin(userDto.getName()))
                .set(User::getPinyin, PinYinUtil.getAllPinyin(userDto.getName()))
                .set(User::getPhone, userDto.getPhone())
                .set(User::getParentId, managerUserId)
                .eq(User::getId, userId)
                .update(new User());

        //处理部门
        localDeptUserService.lambdaUpdate()
                .eq(DeptUser::getUserId, userId)
                .eq(DeptUser::getTenantId, corpId)
                .remove();
        deptLeaderService.lambdaUpdate()
                .eq(DeptLeader::getUserId, userId)
                .eq(DeptLeader::getTenantId, corpId)
                .remove();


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


///处理角色
        localUserRoleService.lambdaUpdate()
                .eq(UserRole::getUserId, userId)
                .remove();
//        List<QueryRoleDto.ListDTO.RolesDTO> roleList = userDto.getRoleList();
        List<String> roleIdList = userDto.getRoleIdList();
        if (CollUtil.isNotEmpty(roleIdList)) {
            for (String s : roleIdList) {

//            }
//            for (QueryRoleDto.ListDTO.RolesDTO rolesDTO : roleList) {
                UserRole roleUser = new UserRole();
                roleUser.setUserId(userId);
                roleUser.setRoleId(s);
                roleUser.setTenantId(corpId);
                localUserRoleService.save(roleUser);
            }
        }

        return R.success();
    }

    @Override
    public R changeUserDept(String userId, List<String> list) {

        localDeptUserService.lambdaUpdate().eq(DeptUser::getUserId, userId).remove();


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
        localUserRoleService.lambdaUpdate()
                .eq(UserRole::getUserId, userId)
                .remove();

        for (String roleId : list) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            localUserRoleService.save(userRole);
        }

        return R.success();
    }
}
