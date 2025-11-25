package cc.flyflow.outer.api.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @className: MatchCondition
 * @author: xiaoge
 * @date: 2025/10/3 9:56
 * @Version: 1.0
 * @description:
 */
@Data
public class MatchCondition {


    /**
     * 检查类型  false表示页面静态检查  true表示远程检查
     */
    private Boolean checkFrom = false;
    /**
     * false:或|| true： 且&&
     */

    @Schema(description = "false:或|| true： 且&&")
    private Boolean mode;
    /**
     * 条件组之间的关系
     */

    @Schema(description = "条件组之间的关系")
    private Boolean groupRelationMode;



    @Schema(hidden = true)
    private  List<Map<Object,Object>> groupRelation;
    /**
     * 条件列表
     */

    @Schema(description = "条件列表")
    private List<GroupCondition> conditionList;

    private Boolean error;

    private String placeHolder;

}
