package cc.flyflow.outer.api.dto.third;

import cc.flyflow.outer.api.constants.ValidGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelGroupDto {

    /**
     * 标签组名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "标签组名称不能为空")
    private String name;

    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "标签组编码不能为空")
    private String id;

    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "标签组状态不能为空")
    private Integer status;


    private List<LabelDto> labelList;

}
