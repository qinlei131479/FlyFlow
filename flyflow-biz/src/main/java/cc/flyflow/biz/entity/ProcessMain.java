package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.constants.ValidGroup;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


/**
 * 流程主表
 */

@Schema(description = "流程主表")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_main", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessMain extends BaseEntity {


    /**
     * 表单名称
     */

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "表单名称不能为空_col")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;

    /**
     * 图标配置
     */

    @Schema(description = "图标配置", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "表单头像不能为空_col")
    @com.mybatisflex.annotation.Column("logo_col")
    private String logo;


    /**
     * 分组ID
     */

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "请设置分组_col")
    @com.mybatisflex.annotation.Column("group_id_col")
    private String groupId;


    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("sort_col")
    private Integer sort;


    /**
     * 范围描述显示
     */

    @Schema(description = "范围描述显示")
    @com.mybatisflex.annotation.Column("range_show_col")
    private String rangeShow;

    /**
     * 唯一性id
     */

    @Schema(description = "唯一性id")
    @com.mybatisflex.annotation.Column("unique_id_col")
    private String uniqueId;


}
