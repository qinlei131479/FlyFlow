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
import cc.flyflow.inner.api.entity.BaseEntity;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/28 15:51
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.FS, matchIfMissing = false)
public class FsSyncServiceImpl implements DeptSyncEventApi, RoleSyncEventApi, UserSyncEventApi {


    private List<DeptDto> listDept(String deptId) {
        List<DeptDto> temp = new ArrayList<>();
        List<DeptDto> deptDtoList = deptApi.queryDeptList(deptId);
        temp.addAll(deptDtoList);
        return temp;
    }
    public R syncUser(String phone) {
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


        return R.success();
    }

    public Set<String> syncUser(List<String> deptIdList){

        //同步下来的用户id
        Set<String> userIdSet = new HashSet<>();


        for (String s1 : deptIdList) {
            List<UserDto> userDtoList = userApi.queryUserListByDept(s1);
            if(CollUtil.isEmpty(userDtoList)){
                continue;
            }
            Set<String> collect = userDtoList.stream().map(UserDto::getId).collect(Collectors.toSet());
            List<User> dbUserList = localUserService.queryChain().select(User::getId).in(User::getId, collect).list();
            Set<String> idDbSet = dbUserList.stream().map(BaseEntity::getId).collect(Collectors.toSet());
            for (UserDto userDto : userDtoList) {
                String id = userDto.getId();
                if(idDbSet.contains(id)){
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

        return userIdSet;

    }

    public List<String> syncDept(){
        localDeptService.remove(QueryWrapper.create());
        deptLeaderService.remove(QueryWrapper.create());

        //递归查询所有的部门
        List<DeptDto> deptDtoList = listDept(null);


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


        return  deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
    }
    /**
     * 同步所有的数据
     *
     * @return
     */
    public R syncAllData() {



        List<String> list = syncDept();

        for (String s : list) {
            syncUser(CollUtil.newArrayList(s));

        }




        return R.success();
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
        entity.setPassword(IdUtil.fastSimpleUUID());
        //TODO 不同步手机号
        entity.setPhone(mobile);
        entity.setStatus(status);
//        entity.setStatus(active ? StatusEnum.ENABLE.getValue() : StatusEnum.DISABLE.getValue());

        entity.setFsAccount(YesNoEnum.YES.getValue());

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


    @Override
    public R<Object> createDept(String s, String s1, String s2) {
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

        return R.success();
    }

    @Override
    public R modifyDept(String deptId, List<String> list, String name, String parentid) {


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


        return R.success();
    }

    @Override
    public R<Object> deleteRole(String s) {



        return R.success();
    }

    @Override
    public R<Object> createUser(String userId) {
        {
            //删除
            long count = localUserService.count(QueryWrapper.create().eq(User::getId, userId));
            if(count>0){
                return R.success();
            }

        }


        UserDto userDto = userApi.queryDetail(userId);
        log.info("新增用户信息：{}", userDto);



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



        return R.success();
    }

    @Override
    public R<Object> modifyUser(String userId) {



        return R.success();
    }

    @Override
    public R<Object> changeUserDept(String userId, List<String> list) {



        return R.success();
    }

    @Override
    public R<Object> changeUserRole(String userId, List<String> list) {



        return R.success();
    }
}
