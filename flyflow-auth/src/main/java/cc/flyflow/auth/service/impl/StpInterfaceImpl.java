package cc.flyflow.auth.service.impl;

import cc.flyflow.inner.api.config.RolePermissionConfigVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/6/1 8:20
 */
@Component
public class StpInterfaceImpl implements StpInterface {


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
        if (rolePermissionConfigVO.getAllPermission().booleanValue()) {
            return ApiStrategyFactory.getStrategy().loadAllPermissionIdList();

        }
        List<String> list = ApiStrategyFactory.getStrategy().loadPermissionIdListByUserId(Convert.toStr(loginId));

        List<String> disablePermission = rolePermissionConfigVO.getDisablePermission();
        if (CollUtil.isNotEmpty(disablePermission)) {
            list.removeAll(disablePermission);
        }
        return list;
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
        if (rolePermissionConfigVO.getAllPermission().booleanValue()) {
            return CollUtil.newArrayList(FlyFlowConstant.Organization.ROOT_ROLE);
        }
        return ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(Convert.toStr(loginId));
    }
}
