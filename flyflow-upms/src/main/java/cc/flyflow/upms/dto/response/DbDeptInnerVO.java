package cc.flyflow.upms.dto.response;

import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.upms.entity.Dept;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 部门vo
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "部门vo")
@Data
public class DbDeptInnerVO extends Dept {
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
