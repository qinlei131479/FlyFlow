package cc.flyflow.outer.api.dto.third;

import cc.flyflow.outer.api.constants.ValidGroup;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelDto {

    /**
     * 标签组名字
     */
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "标签名称不能为空")
    private String name;

    private String id;


}
