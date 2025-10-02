package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 参数数据
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "参数数据")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "param_data", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ParamData extends BaseEntity {


    /**
     * 参数组id
     */
    @Schema(description = "参数组id")
    @com.mybatisflex.annotation.Column("param_group_key_col")
    private String paramGroupKey;

    /**
     * 表单数据
     */
    @Schema(description = "表单数据")
    @com.mybatisflex.annotation.Column("data_col")
    private String data;


    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("param_key_col")
    private String paramKey;


}
