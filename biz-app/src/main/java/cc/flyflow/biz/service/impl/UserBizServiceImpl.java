package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.service.ITenantService;
import cc.flyflow.biz.service.IUserBizService;
import cc.flyflow.biz.vo.UserListQueryVO;
import cc.flyflow.biz.vo.third.UserDtoExtension;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.RoleDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
public class UserBizServiceImpl  implements IUserBizService {

 
    @Resource
    private IMenuService menuService;


    @Value("${role.allPermission}")
    private Boolean allPermission;


    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    @Override
    public R<List<TenantDto>> queryTenantListByPhone(String phone) {
        ITenantService tenantService = SpringUtil.getBean(ITenantService.class);

        List<Tenant> list = tenantService.lambdaQuery()
                .eq(Tenant::getStatus, StatusEnum.ENABLE.getValue())

                .list();
        List<TenantDto> tenantDtoList=new ArrayList<>();

        for (Tenant tenant : list) {
            TenantUtil.put(tenant.getTenantId());
            List<String> tenantIdList = ApiStrategyFactory.getStrategy().queryTenantIdListByPhone(phone);
            if(!tenantIdList.isEmpty()){
                TenantDto tenantDto=new TenantDto();
                tenantDto.setTenantId(tenant.getTenantId());
                tenantDto.setName(tenant.getName());
                tenantDtoList.add(tenantDto);
            }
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
        String userId = StpUtil.getLoginIdAsString();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);


        UserDtoExtension userDtoExtension = BeanUtil.copyProperties(user, UserDtoExtension.class);

        Set<String> roleKeySet = null;
        if (allPermission) {
            List<RoleDto> roleDtos = ApiStrategyFactory.getStrategy().loadAllRole();
            roleKeySet = roleDtos.stream().map(w -> w.getId()).collect(Collectors.toSet());
        } else {
            List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(userId);
            roleKeySet = CollUtil.newHashSet(strings);
        }


        userDtoExtension.setRoles(roleKeySet);
        if (CollUtil.isNotEmpty(roleKeySet)) {
            userDtoExtension.setPerms(menuService.listRolePerms(roleKeySet).getData());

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

        PageResultDto<UserDto> resultDto = ApiStrategyFactory.getStrategy().queryUserList(userQueryDto);
        return R.success(resultDto);

    }

}
