package cc.flyflow.inner.api.dto.node;

import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.inner.api.dto.node.parent.SuperUserRootNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@JsonTypeName("0")
@Data
public class RootNode extends SuperUserRootNode {


    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    private HttpSetting dynamicFormConfig;

    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;

}
