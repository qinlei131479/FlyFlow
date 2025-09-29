package cc.flyflow.upms.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 字典类型
 */
@Schema(description = "字典类型")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "dict_type", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class DictType extends BaseEntity {
    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    @Column("name_col")
    private String name;

    /**
     * 类型编码
     */
    @Schema(description = "类型编码")
    @Column("code_col")
    private String code;

    /**
     * 状态(0:正常;1:禁用)
     */
    @Schema(description = "状态(0:正常;1:禁用)")
    @Column("status_col")
    private Integer status;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @Column("remark_col")
    private String remark;

    /**
     * 数据类型 普通列表list  树形tree
     */
    @Schema(description = "数据类型 普通列表list  树形tree")
    @Column("data_type_col")
    private String dataType;

}
