package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.config.ExpireSetting;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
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
@JsonTypeName("15")
@Data
public class ClaimNode extends SuperUserNode {

    /**
     * 过期设置
     */

    @Schema(description = "过期设置")
    private ExpireSetting expireSetting;
    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;



}
