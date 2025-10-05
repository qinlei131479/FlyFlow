package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;


@Schema
@Data
public class ProcessDto {

    /**
     * 唯一性id
     */

    @Schema(description = "唯一性id")
    private String uniqueId;
    /**
     * 设置项
     */

    @Schema(description = "设置项")
    private FlowSettingDto settings;
    /**
     * 流程组id
     */
    @Schema(description = "流程组id")
    private String groupId;

    /**
     * 表单设置内容
     */

    @Schema(description = "表单设置内容")
    private List<FormItemVO> formItems;
    /**
     * 流程名称
     */
    private String name;
}
