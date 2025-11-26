package cc.flyflow.inner.api.dto;

import cc.flyflow.outer.api.dto.flow.MatchCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;


/**
 * @author xiaoge
 */
@Schema
@Data
public class CheckConditionMatchDto {
    /**
     * 节点条件
     */

    @Schema(description = "节点条件")
    private MatchCondition node;
    /**
     * 参数
     */

    @Schema(description = "参数")
    private Map<String, Object> paramMap;

}
