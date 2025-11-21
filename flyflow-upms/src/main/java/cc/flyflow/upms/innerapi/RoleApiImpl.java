package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.RoleApi;
import cc.flyflow.outer.api.dto.third.RoleDto;
import cc.flyflow.upms.entity.Role;
import cc.flyflow.upms.service.ILocalRoleService;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @className: RoleApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:20
 * @Version: 1.0
 * @description:
 */
@Component
public class RoleApiImpl implements RoleApi {
    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        ILocalRoleService localRoleService = SpringUtil.getBean(ILocalRoleService.class);

        List<Role> roleList = localRoleService.list();


        List<RoleDto> roleDtoList = new ArrayList<>();
        for (Role role : roleList) {
            RoleDto roleDto = RoleDto.builder().id(role.getKey())
                    .name(role.getName())
                    .status(role.getStatus())
                    .build();
            roleDtoList.add(roleDto);

        }

        return roleDtoList;
    }
}
