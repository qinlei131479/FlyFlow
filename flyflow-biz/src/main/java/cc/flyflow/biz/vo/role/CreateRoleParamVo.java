package cc.flyflow.biz.vo.role;

import cc.flyflow.common.dto.third.RoleDto;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/21 16:19
 */
@Data
public class CreateRoleParamVo extends RoleDto {
    /**
     * 租户id
     */
    private String tenantId;

}
