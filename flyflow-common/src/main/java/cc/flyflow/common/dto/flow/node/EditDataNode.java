package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("13")
@Data
public class EditDataNode extends Node {
    private static final long serialVersionUID = 1L;
    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    private List<FormItemVO.DynamicFormConfig> dynamicFormConfig;
}
