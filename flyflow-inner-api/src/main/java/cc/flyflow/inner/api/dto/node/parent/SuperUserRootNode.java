package cc.flyflow.inner.api.dto.node.parent;

import cc.flyflow.inner.api.dto.node.Node;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/4 21:24
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
public class SuperUserRootNode extends Node {

    /**
     * 表单权限
     */

    @Schema(description = "表单权限")
    private Map<String, String> formPerms;
    /**
     * 会签完成比例
     */

    @Schema(description = "会签完成比例")
    private BigDecimal completeRate;
    /**
     * 完成数量
     */
    private Integer completeNum = 100;
    /**
     * 完成类型 true表示比例 false表示数量
     */
    private Boolean completeType = true;
    /**
     * 多人审批方式
     */

    @Schema(description = "多人审批方式")
    private Integer multipleMode;


}
