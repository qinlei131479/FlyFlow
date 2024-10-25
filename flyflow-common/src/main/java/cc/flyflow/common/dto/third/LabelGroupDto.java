package cc.flyflow.common.dto.third;

import cc.flyflow.common.constants.ValidGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelGroupDto {

    /**
     * 标签组名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "标签组名称不能为空")
    private String name;

    @NotBlank(groups = {ValidGroup.Crud.Create.class},message = "标签组id不能为空")
    private String id;

    @NotNull(groups = {ValidGroup.Crud.Create.class},message = "标签组状态不能为空")
    private Integer status;


    private List<LabelDto> labelList;

}
