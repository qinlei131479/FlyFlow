package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.RoleDto;
import cc.flyflow.upms.service.IRoleBizService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class RoleBizServiceImpl implements IRoleBizService {


    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R<List<RoleDto>> queryAll() {
        List<RoleDto> roleDtoList = ApiStrategyFactory.getStrategy().loadAllRole();
        return R.success(roleDtoList);
    }


}
