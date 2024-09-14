package cc.flyflow.common.dto.third;

import cc.flyflow.common.constants.ValidGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleDto {

    /**
     * 角色名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "角色名称不能为空")
    private String name;
    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "角色id不能为空")
    private String id;
    @NotNull(groups = {ValidGroup.Crud.Create.class},message = "角色状态不能为空")
    private Integer status;

    private String tenantId;

}
