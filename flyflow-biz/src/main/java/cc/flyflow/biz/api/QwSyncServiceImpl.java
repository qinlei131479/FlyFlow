package cc.flyflow.biz.api;


import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.PageResultSyncDto;
import cc.flyflow.common.dto.third.UserDetailDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.sync.api.biz.DeptSyncEventApi;
import cc.flyflow.common.sync.api.biz.RoleSyncEventApi;
import cc.flyflow.common.sync.api.biz.UserSyncEventApi;
import cc.flyflow.common.sync.api.third.DeptApi;
import cc.flyflow.common.sync.api.third.UserApi;
import cc.flyflow.common.utils.AvatarUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:04
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.QW, matchIfMissing = false)
public class QwSyncServiceImpl implements DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    public void syncDept() {
        localDeptService.remove(QueryWrapper.create());
        deptLeaderService.remove(QueryWrapper.create());


        String deptRootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        List<DeptDto> deptDtoList = deptApi.queryDeptList(null);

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
            List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
            for (String s : leaderUserIdList) {
                DeptLeader entity = new DeptLeader();
                entity.setUserId(s);
                entity.setDeptId(deptDto.getId());
                deptLeaderService.save(entity);
            }

        }
    }

    public R syncUser(String phone){
        UserApi userApi = SpringUtil.getBean(UserApi.class);
        String userIdByPhone = userApi.getUserIdByPhone(phone);
        if(StrUtil.isBlank(userIdByPhone)){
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

    public void syncUser() {

        String currentUserId = UserUtil.getCurrentUserIdWithoutTokenCheck();

        //同步用户信息
        localUserService.remove(QueryWrapper.create().ne(User::getId, currentUserId, StrUtil.isNotBlank(currentUserId)));

        localDeptUserService.remove(QueryWrapper.create());

        String cursor = null;
        while (true) {

            PageResultSyncDto<UserDto> pageResultSyncDto = userApi.queryUserList(cursor);
            cursor = pageResultSyncDto.getCursor();
            List<UserDto> records = pageResultSyncDto.getRecords();
            if (CollUtil.isEmpty(records)) {
                break;
            }

            for (UserDto userDto : records) {
                String id = userDto.getId();
                List<String> deptIdList = userDto.getDeptIdList();

                for (String s : deptIdList) {
                    DeptUser entity = new DeptUser();
                    entity.setUserId(id);
                    entity.setDeptId(s);
                    localDeptUserService.save(entity);
                }

                User one = localUserService.getOne(QueryWrapper.create().eq(User::getId, id));
                if (one != null) {
                    continue;
                }
                UserDetailDto userDetailDto = userApi.queryDetail(id);
                saveUserToDb(userDetailDto.getStatus(), userDetailDto.getName(), id,
                        userDetailDto.getPhone(), userDetailDto.getParentId(), userDetailDto.getAvatarUrl()
                );

            }

            if (StrUtil.isBlank(cursor)) {
                break;
            }

        }
    }

    /**
     * 同步所有的数据
     *
     * @return
     */
    public R syncAllData() {
        //同步部门信息

        syncDept();
        syncUser();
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


    private void saveUserToDb(Integer status, String userDtoName, String userid, String mobile, String parentUserId,
                              String avatar) {


        User entity = new User();
        entity.setId(userid);
        entity.setName(userDtoName);
        entity.setParentId(parentUserId);

        entity.setPy(PinYinUtil.getFirstPinYin(userDtoName));
        entity.setPinyin(PinYinUtil.getAllPinyin(userDtoName));


//        entity.setPassword(IdUtil.fastSimpleUUID());
        entity.setPhone(mobile);
        entity.setStatus(status);
        if (StrUtil.isBlank(avatar)) {
            avatar = fileService.generateUserNameAvatar(userDtoName).getData();
        }
        entity.setAvatarUrl(avatar);

//        entity.setStatus(active ? StatusEnum.ENABLE.getValue() : StatusEnum.DISABLE.getValue());


        entity.setQwAccount(YesNoEnum.YES.getValue());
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
    private IFileService fileService;

    @Resource
    private DeptApi deptApi;


    /**
     * 创建部门
     * {
     * "allFieldsMap": {
     * "ParentId": "3",
     * "ChangeType": "create_party",
     * "CreateTime": "1718716657",
     * "Event": "change_contact",
     * "ToUserName": "wwbb02340a1a819c67",
     * "FromUserName": "sys",
     * "MsgType": "event",
     * "Id": "7"
     * },
     * "toUserName": "wwbb02340a1a819c67",
     * "fromUserName": "sys",
     * "createTime": 1718716657,
     * "msgType": "event",
     * "event": "change_contact",
     * "changeType": "create_party",
     * "extAttrs": {
     * "items": []
     * },
     * "id": "7",
     * "parentId": "3",
     * "scanCodeInfo": {},
     * "sendPicsInfo": {
     * "picList": []
     * },
     * "sendLocationInfo": {},
     * "approvalInfo": {}
     * }
     *
     * @param s  部门id
     * @param s1 部门名称
     * @param s2 上级部门id
     * @return
     */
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
//        UserRole entity = new UserRole();
//        entity.setUserId(userId);
//        entity.setRoleId(roleId);
//
//
//        localUserRoleService.save(entity);
        return R.success();
    }

    @Override
    public R deleteRole(String roleId, String userId) {
        localUserRoleService
                .remove(QueryWrapper.create() .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, roleId));
        return R.success();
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

    @Override
    public R createUser(String userId) {

        {
            //删除
            localUserService.remove(QueryWrapper.create().eq(User::getId, userId));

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
        localUserService.updateChain().eq(User::getId, userId).set(User::getStatus,
                StatusEnum.DISABLE.getValue()).update( );
//        localDeptUserService.lambdaUpdate().eq(DeptUser::getUserId, userId).remove();
        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getUserId, userId));
        localUserRoleService.remove(QueryWrapper.create().eq(UserRole::getUserId, userId));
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

        localUserService.updateChain()
                .set(User::getQwAccount, YesNoEnum.YES.getValue())
                .set(User::getName, userDto.getName())
                .set(User::getPy, PinYinUtil.getFirstPinYin(userDto.getName()))
                .set(User::getPinyin, PinYinUtil.getAllPinyin(userDto.getName()))
                .set(User::getPhone, userDto.getPhone())
                .set(User::getParentId, managerUserId)
                .eq(User::getId, userId)
                .update();

        //处理部门
        localDeptUserService

                .remove(QueryWrapper.create()  .eq(DeptUser::getUserId, userId)
                        .eq(DeptUser::getTenantId, corpId));
        deptLeaderService

                .remove(QueryWrapper.create()    .eq(DeptLeader::getUserId, userId)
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


///处理角色
//        localUserRoleService.lambdaUpdate()
//                .eq(UserRole::getUserId, userId)
//                .remove();
////        List<QueryRoleDto.ListDTO.RolesDTO> roleList = userDto.getRoleList();
//        List<String> roleIdList = userDto.getRoleIdList();
//        if (CollUtil.isNotEmpty(roleIdList)) {
//            for (String s : roleIdList) {
//
////            }
////            for (QueryRoleDto.ListDTO.RolesDTO rolesDTO : roleList) {
//                UserRole roleUser = new UserRole();
//                roleUser.setUserId(userId);
//                roleUser.setRoleId(s);
//                roleUser.setTenantId(corpId);
//                localUserRoleService.save(roleUser);
//            }
//        }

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
