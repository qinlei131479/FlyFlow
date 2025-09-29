package cc.flyflow.outer.api.dto.third;

import cc.flyflow.outer.api.constants.ValidGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostDto {

    /**
     * 岗位名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "岗位名称不能为空")
    private String name;
    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "岗位编码不能为空")
    private String id;
    @NotNull(groups = {ValidGroup.Crud.Create.class},message = "岗位状态不能为空")
    private Integer status;


}
