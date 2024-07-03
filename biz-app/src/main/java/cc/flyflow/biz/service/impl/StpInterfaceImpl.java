package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.vo.RolePermissionConfigVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/1 8:20
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private IMenuService menuService;


    @Resource
    private RolePermissionConfigVO rolePermissionConfigVO;

    /**
     * 返回指定账号id所拥有的权限码集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 该账号id具有的权限码集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        if(rolePermissionConfigVO.getAllPermission()){
            Set<String> data = menuService.listRolePerms(CollUtil.newHashSet(FlyFlowConstant.Organization.ROOT_ROLE)).getData();
            return CollUtil.newArrayList(data);
        }
        List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(Convert.toStr(loginId));
        if(CollUtil.isEmpty(strings)){
            return new ArrayList<>();
        }
        Set<String> data = menuService.listRolePerms(CollUtil.newHashSet(strings)).getData();
        List<String> disablePermission = rolePermissionConfigVO.getDisablePermission();
        if(CollUtil.isNotEmpty(disablePermission)){
            data.removeAll(disablePermission);
        }
        return CollUtil.newArrayList(data);
    }

    /**
     * 返回指定账号id所拥有的角色标识集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 该账号id具有的角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if(rolePermissionConfigVO.getAllPermission()){
            return CollUtil.newArrayList(FlyFlowConstant.Organization.ROOT_ROLE);
        }
        List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(Convert.toStr(loginId));
        return strings;
    }
}
