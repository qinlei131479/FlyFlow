package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.ProcessSettingFieldTypeHandler;
import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import cc.flyflow.inner.api.entity.typehandler.FormItemListFieldTypeHandler;
import cc.flyflow.inner.api.entity.typehandler.NodeFieldTypeHandler;
import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-06
 */

@Schema(description = "<p> </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class Process extends BaseEntity {


    /**
     * 表单ID
     */

    @Schema(description = "表单ID")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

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
     *  表单类型 1 设计表单 2外部表单
     */
    @com.mybatisflex.annotation.Column("form_type_col")
    private Integer formType;

    /**
     * 设置项
     */

    @Schema(description = "设置项", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "设置不能为空_col")
    @com.mybatisflex.annotation.Column(value = "settings_col", typeHandler = ProcessSettingFieldTypeHandler.class, isLarge = true)
    private FlowSettingDto settings;

    /**
     * 分组ID
     */

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "请设置分组_col")
    @com.mybatisflex.annotation.Column("group_id_col")
    private String groupId;

    /**
     * 表单设置内容
     */

    @Schema(description = "表单设置内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "请设置表单")
    @Size(groups = {ValidGroup.Crud.Create.class}, message = "请设置表单",min = 1)
    @com.mybatisflex.annotation.Column(value = "form_items_col", isLarge = true,typeHandler = FormItemListFieldTypeHandler.class)
    private List<FormItemVO> formItems;
    /**
     * pc表单内容
     */
    @Schema(description = "pc表单内容")
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "请设置表单")
    @Size(groups = {ValidGroup.Crud.Create.class}, message = "请设置表单",min = 1)
    @com.mybatisflex.annotation.Column(value = "form_items_pc_col", isLarge = true,typeHandler = FormItemListFieldTypeHandler.class)
    private List<FormItemVO> formItemsPc;

    /**
     * 流程设置内容
     */

    @Schema(description = "流程设置内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {ValidGroup.Crud.Create.class}, message = "请设置流程")
    @com.mybatisflex.annotation.Column(value = "content_col", isLarge = true,typeHandler = NodeFieldTypeHandler.class)
    private Node content;

    /**
     * 备注
     */

    @Schema(description = "备注")
    @com.mybatisflex.annotation.Column("remark_col")
    private String remark;


    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("sort_col")
    private Integer sort;
    /**
     * c
     */
    @com.mybatisflex.annotation.Column("step2_out_form_addr_col")
    private String step2OutFormAddr;
    /**
     * 0 正常 1=隐藏
     */

    @Schema(description = "0 正常 1=隐藏")
    @com.mybatisflex.annotation.Column(value = "is_hidden_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean hidden;


    /**
     * 0 正常 1=停用
     */

    @Schema(description = "0 正常 1=停用")
    @com.mybatisflex.annotation.Column(value = "is_stop_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean stop;

    /**
     * 流程管理员
     */

    @Schema(description = "流程管理员")
    @com.mybatisflex.annotation.Column("admin_id_col")
    private String adminId;


    /**
     * 管理员
     */

    @Schema(description = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "管理员不能为空_col")
    @com.mybatisflex.annotation.Column("admin_col")
    private String admin;

    /**
     * 范围描述显示
     */

    @Schema(description = "范围描述显示")
    @com.mybatisflex.annotation.Column("range_show_col")
    private String rangeShow;

    /**
     * 唯一性id
     */

    @Schema(description = "唯一性id", requiredMode = Schema.RequiredMode.REQUIRED)
    @com.mybatisflex.annotation.Column("unique_id_col")
    @NotBlank(groups = {ValidGroup.Crud.Create.class}, message = "流程id不能为空_col")
    private String uniqueId;


    /**
     * 版本
     */

    @Schema(description = "版本")
    @com.mybatisflex.annotation.Column("version_col")
    private Integer version;


}
