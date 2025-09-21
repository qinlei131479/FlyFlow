package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import cc.flyflow.inner.api.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户字段-数据
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户字段-数据 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "user_field_data",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class UserFieldData  extends BaseEntity {


    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;




    /**
     * 数据
     */
    @Schema(description = "数据")
    @com.mybatisflex.annotation.Column("data_col")
    private String data;

    /**
     * 字段
     */
    @Schema(description = "字段")
    @com.mybatisflex.annotation.Column("key_col")
    private String key;
}
