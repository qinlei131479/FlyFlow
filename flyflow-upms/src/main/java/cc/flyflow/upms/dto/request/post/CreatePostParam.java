package cc.flyflow.upms.dto.request.post;

import cc.flyflow.outer.api.constants.ValidGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostParam {

    /**
     * 岗位名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "岗位名称不能为空")
    private String name;
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "岗位id不能为空")
    private String key;
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "岗位状态不能为空")
    private Integer status;


}
