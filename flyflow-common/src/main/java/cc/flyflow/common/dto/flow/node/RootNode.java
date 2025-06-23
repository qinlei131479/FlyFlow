package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.node.parent.SuperUserRootNode;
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
@JsonTypeName("0")
@Data
public class RootNode extends SuperUserRootNode {
    private static final long serialVersionUID = 1L;


    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    private HttpSetting dynamicFormConfig;

    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List operList;


}
