package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.RoleDto;

import java.util.List;

/**
 * @className: RoleApi
 * @author: xiaoge
 * @date: 2025/9/28 16:20
 * @Version: 1.0
 * @description:
 */
public interface RoleApi {

    /**
     * 获取所有的角色
     *
     * @return
     */
    List<RoleDto> loadAllRole();
}
