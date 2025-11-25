package cc.flyflow.inner.api.dto.node.parent;

import cc.flyflow.inner.api.dto.node.Node;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author xiaoge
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



}
