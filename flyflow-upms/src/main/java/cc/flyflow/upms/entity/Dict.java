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
 * 字典
 */
@Schema(description = "字典")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "dict", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class Dict extends BaseEntity {
    /**
     * 字典类型编码
     */
    @Schema(description = "字典类型编码")
    @Column("type_code_col")
    private String typeCode;

    /**
     * 字典项名称
     */
    @Schema(description = "字典项名称")
    @Column("name_col")
    private String name;


    /**
     * 字典项值
     */
    @Schema(description = "字典项值")
    @Column("value_col")
    private String value;
    /**
     * 上级字典
     */
    @Schema(description = "上级字典")
    @Column("parent_value_col")
    private String parentValue;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @Column("sort_col")
    private Integer sort;

    /**
     * 状态(1:正常;0:禁用)
     */
    @Schema(description = "状态(1:正常;0:禁用)")
    @Column("status_col")
    private Integer status;


    /**
     * 备注
     */
    @Schema(description = "备注")
    @Column("remark_col")
    private String remark;


}
