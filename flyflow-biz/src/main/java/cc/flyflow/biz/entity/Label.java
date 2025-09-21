package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import cc.flyflow.inner.api.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 标签
 * @author Vincent
 * @since 2023-07-06
 */

@Schema(description = "标签")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "label",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class Label extends BaseEntity {

    /**
     * 名字
     */

    @Schema(description = "名字_col")
    @Column("name_col")
    private String name;


    /**
     * 唯一编码
     */

    @Schema(description = "唯一编码")
    @Column("key_col")
    private String key;
    /**
     * 标签组key
     */
    @Schema(description = "标签组key")
    @Column("label_group_key_col")
    private String labelGroupKey;



}
