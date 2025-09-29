package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.RoleDto;

import java.util.List;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface IRoleBizService {


    /**
     * 查询所有角色
     *
     * @return
     */
    R<List<RoleDto>> queryAll();


}
