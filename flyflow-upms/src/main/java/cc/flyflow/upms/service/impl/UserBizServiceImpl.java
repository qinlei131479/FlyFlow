package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.config.RolePermissionConfigVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TenantDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserQueryDto;
import cc.flyflow.upms.dto.request.UserListQueryVO;
import cc.flyflow.upms.dto.response.CurrentUserDetail;
import cc.flyflow.upms.dto.response.UserListDto;
import cc.flyflow.upms.service.ILocalUserService;
import cc.flyflow.upms.service.IRoleMenuService;
import cc.flyflow.upms.service.IUserBizService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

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

        List<cc.flyflow.outer.api.dto.third.TenantDto> list =
                ApiStrategyFactory.getStrategy().queryUserTenantListByPhone(phone);

        List<TenantDto> tenantDtoList = new ArrayList<>();

        for (cc.flyflow.outer.api.dto.third.TenantDto tenant : list) {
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
    public R<CurrentUserDetail> getCurrentUserDetail() {
        String userId = UserUtil.getCurrentUserId();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);


        CurrentUserDetail currentUserDetail = BeanUtil.copyProperties(user, CurrentUserDetail.class);

        Set<String> roleKeySet = null;
        if (rolePermissionConfigVO.getAllPermission().booleanValue()) {
            roleKeySet = CollUtil.newHashSet(FlyFlowConstant.Organization.ROOT_ROLE);
        } else {
            List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(userId);
            roleKeySet = CollUtil.newHashSet(strings);
        }


        currentUserDetail.setRoles(roleKeySet);
        if (CollUtil.isNotEmpty(roleKeySet)) {
            Set<String> data = roleMenuService.listRolePerms(roleKeySet).getData();
            List<String> disablePermission = rolePermissionConfigVO.getDisablePermission();
            if (CollUtil.isNotEmpty(disablePermission)) {
                data.removeAll(disablePermission);
            }
            currentUserDetail.setPerms(data);

        } else {
            currentUserDetail.setPerms(new HashSet<>());
        }


        return R.success(currentUserDetail);
    }


    /**
     * 用户管理 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */
    @Override
    public R<PageResultDto<UserListDto>> queryList(UserListQueryVO userListQueryVO) {

        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setDeptId(userListQueryVO.getDeptId());
        userQueryDto.setKeywords(userListQueryVO.getKeywords());
        userQueryDto.setStatus(userListQueryVO.getStatus());
        userQueryDto.setName(userListQueryVO.getName());
        userQueryDto.setDeptIdList(userListQueryVO.getDeptIdList());
        userQueryDto.setPageNum(userListQueryVO.getPageNum());
        userQueryDto.setPageSize(userListQueryVO.getPageSize());
        if(CollUtil.isNotEmpty(userListQueryVO.getLabelValueList())){
            userQueryDto.setLabelKey(userListQueryVO.getLabelValueList().get(1));
            userQueryDto.setLabelGroupKey(userListQueryVO.getLabelValueList().get(0));
        }
        PageResultDto<UserListDto> userListDtoPageResultDto = localUserService.queryLocalList(userQueryDto);
        return R.success(userListDtoPageResultDto);

    }

}
