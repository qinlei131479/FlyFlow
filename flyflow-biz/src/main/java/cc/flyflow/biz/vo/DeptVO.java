package cc.flyflow.biz.vo;

import cc.flyflow.biz.entity.Dept;
import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 部门vo
 */
@Schema(description = "部门vo")
@Data
public class DeptVO extends Dept {
    /**
     * 部门主管
     */

    @Schema(description = "部门主管")
    private List<NodeUser> leaderUser;
    /**
     * 树形层级
     */
    private Integer level;
    /**
     * 部门主管的id字符串 以逗号分隔
     */
    private String leaderIdStr;

}
