package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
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
@JsonTypeName("15")
@Data
public class ClaimNode extends SuperUserNode {


    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List operList;
}
