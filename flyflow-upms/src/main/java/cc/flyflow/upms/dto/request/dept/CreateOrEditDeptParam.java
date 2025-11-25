package cc.flyflow.upms.dto.request.dept;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 部门vo
 *
 * @author xiaoge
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
    @NotBlank(message = "部门名称不能为空")
    private String name;

    /**
     * 上级部门id
     */
    @NotBlank(message = "上级部门id不能为空")
    private String parentId;

    /**
     * 排序
     */
    @NotNull
    private Integer sort;

    /**
     * 租户ID
     */
    @Null(message = "不能传递租户id")
    private String tenantId;

    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 部门主管
     */
    @Schema(description = "部门主管")
    private List<NodeUser> leaderUser;

}

