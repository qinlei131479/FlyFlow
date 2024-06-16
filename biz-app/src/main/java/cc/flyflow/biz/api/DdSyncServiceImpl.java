package cc.flyflow.biz.api;

import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.RoleDto;
import cc.flyflow.common.utils.AvatarUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.dingtalk.api.DeptSyncEventApi;
import cc.flyflow.dingtalk.api.RoleSyncEventApi;
import cc.flyflow.dingtalk.api.TenantSyncEventApi;
import cc.flyflow.dingtalk.api.UserSyncEventApi;
import cc.flyflow.dingtalk.dto.*;
import cc.flyflow.dingtalk.request.DeptRequestService;
import cc.flyflow.dingtalk.request.RoleRequestService;
import cc.flyflow.dingtalk.request.UserRequestService;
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
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:04
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = "ddsass", matchIfMissing = false)
public class DdSyncServiceImpl implements TenantSyncEventApi, DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    @Transactional
    @Override
    public R auth(OrgSuiteAuthDto orgSuiteAuthDto) {

        String tenantId = TenantUtil.get();
        TenantUtil.put(tenantId);
        log.info("钉钉授权信息:{} 租户id:{}", JsonUtil.toJSONString(orgSuiteAuthDto), tenantId);
        try {
            OrgSuiteAuthDto.AuthCorpInfoDTO authCorpInfo = orgSuiteAuthDto.getAuthCorpInfo();
            OrgSuiteAuthDto.AuthUserInfoDTO authUserInfo = orgSuiteAuthDto.getAuthUserInfo();
            OrgSuiteAuthDto.AuthScopeDTO authScope = orgSuiteAuthDto.getAuthScope();
            OrgSuiteAuthDto.AuthInfoDTO authInfo = orgSuiteAuthDto.getAuthInfo();


            //先删除旧的数据
            cancelAuth(tenantId);
            //创建租户
            Tenant tenant = new Tenant();
            tenant.setName(authCorpInfo.getCorpName());
            tenant.setAdminId(authUserInfo.getUserId());
            tenant.setAdminName("");
            tenant.setStatus(StatusEnum.ENABLE.getValue());
            tenant.setAdminPhone("");
            tenant.setTenantId(tenantId);


            localTenantService.save(tenant);

            //创建部门

            {

                List<DeptDto> temp = new ArrayList<>();

                List<DeptDto> deptDtoList = deptRequestService.queryDeptList(null, tenantId);
                for (DeptDto deptDto : deptDtoList) {
                    deptDto.setStatus(StatusEnum.ENABLE.getValue());
                }
                temp.addAll(deptDtoList);


                for (DeptDto deptDto : deptDtoList) {
                    List<DeptDto> list = list(Long.parseLong(deptDto.getId()), tenantId);
                    temp.addAll(list);
                }

                String deptRootId = ApiStrategyFactory.getStrategy().getDeptRootId();

                String pid = deptDtoList.get(0).getParentId();
                QueryDeptDetailDto queryDeptDetailDto = deptRequestService.queryDetail(Long.parseLong(pid),
                        tenantId);
                DeptDto dto = DeptDto.builder().id(String.valueOf(queryDeptDetailDto.getDeptId()))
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
                    QueryDeptDetailDto queryDetail = deptRequestService.queryDetail(Long.parseLong(deptDto.getId()), tenantId);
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
            initRootUser(authUserInfo.getUserId());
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

    private void syncRole() {

        List<RoleDto> roleDtoList = new ArrayList<>();

        long pageIndex = 0L;
        long count = 100L;

        while (true) {
            QueryRoleDto queryRoleDto = roleRequestService.queryList(pageIndex, count, TenantUtil.get());

            List<QueryRoleDto.ListDTO> groupList = queryRoleDto.getList();
            for (QueryRoleDto.ListDTO listDTO : groupList) {
                List<QueryRoleDto.ListDTO.RolesDTO> roles = listDTO.getRoles();
                for (QueryRoleDto.ListDTO.RolesDTO role : roles) {
                    RoleDto build =
                            RoleDto.builder().id(String.valueOf(role.getId()))
                                    .name(role.getName())
                                    .status(StatusEnum.ENABLE.getValue()).build();
                    roleDtoList.add(build);
                }
            }


            Boolean hasMore = queryRoleDto.getHasMore();
            if (!hasMore) {
                break;
            }
            pageIndex = pageIndex + count;

        }


        for (RoleDto roleDto : roleDtoList) {
            cc.flyflow.biz.entity.Role r = new cc.flyflow.biz.entity.Role();
            r.setStatus(StatusEnum.ENABLE.getValue());
            r.setName(roleDto.getName());
            r.setKey(roleDto.getId());
            localRoleService.save(r);


            //查询角色下的用户
            List<String> userIdList = loadUserIdListByRoleId(r.getId(), TenantUtil.get());
            for (String s : userIdList) {
                UserRole entity = new UserRole();
                entity.setRoleId(r.getId());
                entity.setUserId(s);
                localUserRoleService.save(entity);
            }

        }
    }

    private List<String> loadUserIdListByRoleId(String roleId, String tenantId) {
        List<String> userIdList = new ArrayList<>();


        long pageIndex = 0;
        long count = 100;

        while (true) {
            QueryUserIdByRoleDto queryUserIdByRoleDto =
                    userRequestService.queryUserIdListByRole(Long.parseLong(roleId), pageIndex, count, tenantId);
            List<String> collect = queryUserIdByRoleDto.getList().stream().map(cc.flyflow.dingtalk.dto.UserDto::getUserid).collect(Collectors.toList());
            userIdList.addAll(collect);
            Boolean hasMore = queryUserIdByRoleDto.getHasMore();
            if (!hasMore) {
                break;
            }
            pageIndex = pageIndex + count;
        }
        return userIdList;

    }

    /**
     * 根据部门id同步搜易的用户
     *
     * @param deptId
     */
    private void syncUserByDeptId(long deptId) {
        List<cc.flyflow.dingtalk.dto.UserDto> tempList = new ArrayList<>();

        long pageIndex = 0;
        while (true) {
            QueryUserDto queryUserDto = userRequestService.queryUserList(deptId, pageIndex, TenantUtil.get());
            List<cc.flyflow.dingtalk.dto.UserDto> list = queryUserDto.getList();
            tempList.addAll(list);
            if (queryUserDto.getHasMore()) {
                pageIndex = queryUserDto.getNextCursor();
            } else {
                break;
            }

        }
        for (cc.flyflow.dingtalk.dto.UserDto userDto : tempList) {

            String userid = userDto.getUserid();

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

            cc.flyflow.dingtalk.dto.UserDto u = userRequestService.queryUserDetail(userid, TenantUtil.get());


//处理扩展字段
            // userFieldDataService.handle(u, tenantId);


            String avatar = userDto.getAvatar();
            if (StrUtil.isBlank(avatar)) {
                File file = AvatarUtil.generateImg(userDto.getName());
                avatar = fileService.save(FileUtil.readBytes(file), file.getName()).getData();
                file.delete();
            }


            saveUserToDb(userDto.getActive(), userDto.getName(), userid, u.getMobile(), u.getManagerUserId(), avatar);


        }
    }

    private void saveUserToDb(Boolean active, String userDtoName, String userid, String mobile, String parentUserId,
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
        entity.setStatus(active ? StatusEnum.ENABLE.getValue() : StatusEnum.DISABLE.getValue());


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
        List<ProcessMain> processMainList = processMainService.lambdaQuery().list();
        for (ProcessMain processMain : processMainList) {
            combinationGroupService.clear(processMain.getUniqueId());
        }
        return R.success();

    }

    @Resource
    private ILocalTenantService localTenantService;
    @Resource
    private ITenantBizService tenantBizService;

    @Resource
    private RoleRequestService roleRequestService;

    @Resource
    private IProcessMainService processMainService;

    @Resource
    private ILocalRoleService localRoleService;


    @Resource
    private ILocalUserRoleService localUserRoleService;


    @Resource
    private ICombinationGroupService combinationGroupService;


    @Resource
    private DeptRequestService deptRequestService;
    @Resource
    private UserRequestService userRequestService;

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

    /**
     * 循环查询子级
     *
     * @param deptId
     * @return
     */
    private List<DeptDto> list(long deptId, String tenantId) {
        List<DeptDto> temp = new ArrayList<>();

        List<DeptDto> deptDtoList = deptRequestService.queryDeptList(deptId, tenantId);
        for (DeptDto deptDto : deptDtoList) {
            deptDto.setStatus(StatusEnum.ENABLE.getValue());
        }
        temp.addAll(deptDtoList);
        for (DeptDto deptDto : deptDtoList) {
            List<DeptDto> list = list(Long.parseLong(deptDto.getId()), tenantId);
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
        UserDto userDto = userRequestService.queryUserDetail(userId, tenantId);
        log.info("新增用户信息：{}", userDto);


        //处理扩展字段
//        userFieldDataService.handle(userDto, corpId);

        List<Long> deptIdList = userDto.getDeptIdList();


        String avatar = userDto.getAvatar();
        if (StrUtil.isBlank(avatar)) {
            File file = AvatarUtil.generateImg(userDto.getName());
            avatar = fileService.save(FileUtil.readBytes(file), file.getName()).getData();
            file.delete();
        }


        saveUserToDb(userDto.getActive(), userDto.getName(), userId, userDto.getMobile(), userDto.getManagerUserId(), avatar);


        //保存部门用户

        for (Long deptId : deptIdList) {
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

        UserDto userDto = userRequestService.queryUserDetail(userId, corpId);


//处理扩展字段
//        userFieldDataService.handle(userDto, corpId);

        String managerUserId = userDto.getManagerUserId();

        List<Long> deptIdList = userDto.getDeptIdList();

        localUserService.lambdaUpdate()
                .set(User::getName, userDto.getName())
                .set(User::getPy, PinYinUtil.getFirstPinYin(userDto.getName()))
                .set(User::getPinyin, PinYinUtil.getAllPinyin(userDto.getName()))
                .set(User::getPhone, userDto.getMobile())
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
            for (Long l : deptIdList) {
                DeptUser deptUser = new DeptUser();
                deptUser.setUserId(userId);
                deptUser.setDeptId(String.valueOf(l));
                deptUser.setTenantId(corpId);

                localDeptUserService.save(deptUser);


            }


        }
        List<QueryDeptDetailDto> deptLeaderList = userDto.getDeptLeaderList();
        for (QueryDeptDetailDto queryDeptDetailDto : deptLeaderList) {

            if (!queryDeptDetailDto.getLeader()) {
                continue;
            }

            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setUserId(userId);
            deptLeader.setDeptId(String.valueOf(queryDeptDetailDto.getDeptId()));
            deptLeader.setTenantId(corpId);
            deptLeaderService.save(deptLeader);

        }


///处理角色
        localUserRoleService.lambdaUpdate()
                .eq(UserRole::getUserId, userId)
                .remove();
        List<QueryRoleDto.ListDTO.RolesDTO> roleList = userDto.getRoleList();
        if (CollUtil.isNotEmpty(roleList)) {
            for (QueryRoleDto.ListDTO.RolesDTO rolesDTO : roleList) {
                UserRole roleUser = new UserRole();
                roleUser.setUserId(userId);
                roleUser.setRoleId(String.valueOf(rolesDTO.getId()));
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
