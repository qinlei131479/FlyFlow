package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.IRoleBizService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.RoleDto;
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
public class RoleBizServiceImpl  implements IRoleBizService {



    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R queryAll() {
        List<RoleDto> roleDtoList = ApiStrategyFactory.getStrategy().loadAllRole();
        return R.success(roleDtoList);
    }




}
