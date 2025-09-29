package cc.flyflow.outer.api.dto.flow.node;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("13")
@Data
public class EditDataNode extends Node {

    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    private List<FormItemVO.DynamicFormConfig> dynamicFormConfig;


}
