package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.config.Listener;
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
@Schema(description = ": TODO")
@Data
@JsonTypeName("17")
public class HandleNode extends SuperUserNode {


    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;
    /**
     * 监听器
     */

    @Schema(description = "监听器")
    private Listener listener;



}
