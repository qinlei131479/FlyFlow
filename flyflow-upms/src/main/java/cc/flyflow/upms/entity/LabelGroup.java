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
 * 标签组
 *
 * @author Vincent
 * @since 2023-07-06
 */

@Schema(description = "标签组")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "label_group", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class LabelGroup extends BaseEntity {

    /**
     * 名字
     */

    @Schema(description = "名字")
    @Column("name_col")
    private String name;


    /**
     * 唯一编码
     */

    @Schema(description = "唯一编码")
    @Column("key_col")
    private String key;
    /**
     * 岗位状态 1正常2禁用
     */

    @Schema(description = "岗位状态 1正常2禁用")
    @Column("status_col")
    private Integer status;


}
