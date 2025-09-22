package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.service.IUserBizService;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.biz.vo.RolePermissionConfigVO;
import cc.flyflow.biz.vo.UserListQueryVO;
import cc.flyflow.biz.vo.third.UserDtoExtension;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
public class UserBizServiceImpl implements IUserBizService {


    @Resource
    private IRoleMenuService roleMenuService;


    @Resource
    private RolePermissionConfigVO rolePermissionConfigVO;

    @Resource
    private ILocalUserService localUserService;


    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    @Override
    public R<List<TenantDto>> queryTenantListByPhone(String phone) {

        List<cc.flyflow.common.dto.third.TenantDto> list =
                ApiStrategyFactory.getStrategy().queryUserTenantListByPhone(phone);

        List<TenantDto> tenantDtoList = new ArrayList<>();

        for (cc.flyflow.common.dto.third.TenantDto tenant : list) {
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantId(tenant.getTenantId());
            tenantDto.setName(tenant.getName());
            tenantDtoList.add(tenantDto);

        }


        return R.success(tenantDtoList);
    }

    /**
     * 获取当前用户详细信息
     *
     * @return
     */
    @Override
    public R getCurrentUserDetail() {
        String userId = UserUtil.getCurrentUserId();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);


        UserDtoExtension userDtoExtension = BeanUtil.copyProperties(user, UserDtoExtension.class);

        Set<String> roleKeySet = null;
        if (rolePermissionConfigVO.getAllPermission()) {
//            List<RoleDto> roleDtos = ApiStrategyFactory.getStrategy().loadAllRole();
            roleKeySet = CollUtil.newHashSet(FlyFlowConstant.Organization.ROOT_ROLE);
        } else {
            List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(userId);
            roleKeySet = CollUtil.newHashSet(strings);
        }


        userDtoExtension.setRoles(roleKeySet);
        if (CollUtil.isNotEmpty(roleKeySet)) {
            Set<String> data = roleMenuService.listRolePerms(roleKeySet).getData();
            List<String> disablePermission = rolePermissionConfigVO.getDisablePermission();
            if(CollUtil.isNotEmpty(disablePermission)){
                data.removeAll(disablePermission);
            }
            userDtoExtension.setPerms(data);

        } else {
            userDtoExtension.setPerms(new HashSet<>());
        }


        return R.success(userDtoExtension);
    }


    /**
     * 用户管理 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */
    @Override
    public R queryList(UserListQueryVO userListQueryVO) {

        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setDeptId(userListQueryVO.getDeptId());
        userQueryDto.setKeywords(userListQueryVO.getKeywords());
        userQueryDto.setStatus(userListQueryVO.getStatus());
        userQueryDto.setName(userListQueryVO.getName());
        userQueryDto.setDeptIdList(userListQueryVO.getDeptIdList());
        userQueryDto.setPageNum(userListQueryVO.getPageNum());
        userQueryDto.setPageSize(userListQueryVO.getPageSize());
        PageResultDto<UserDto> resultDto = localUserService.queryLocalList(userQueryDto);
        return R.success(resultDto);

    }

}
