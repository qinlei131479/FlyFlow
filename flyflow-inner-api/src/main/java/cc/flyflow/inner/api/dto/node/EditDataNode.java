package cc.flyflow.inner.api.dto.node;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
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
