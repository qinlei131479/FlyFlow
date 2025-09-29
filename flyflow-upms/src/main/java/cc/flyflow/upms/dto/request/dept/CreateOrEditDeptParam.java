package cc.flyflow.upms.dto.request.dept;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 部门vo
 *
 * @author huiju
 */
@Schema(description = "部门vo")
@Data
@EqualsAndHashCode
public class CreateOrEditDeptParam {

    /**
     * 部门ID
     */
    @NotBlank(groups = {ValidGroup.Crud.Update.class})
    private String id;

    /**
     * 部门名
     */
    @NotNull
    @NotBlank
    private String name;

    /**
     * 上级部门id
     */
    private String parentId;

    /**
     * 排序
     */
    @NotNull
    private Integer sort;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 状态
     */
    @NotNull
    private Integer status;

    /**
     * 部门主管
     */
    @Schema(description = "部门主管")
    private List<NodeUser> leaderUser;

}

