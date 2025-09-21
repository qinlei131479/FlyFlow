package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.BoolFieldTypeHandler;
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
 * 用户字段
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户字段 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "user_field",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class UserField  extends BaseEntity {


    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;


    /**
     * 字段类型
     */
    @Schema(description = "字段类型")
    @com.mybatisflex.annotation.Column("type_col")
    private String type;

    /**
     * 是否必填
     */
    @Schema(description = "是否必填")
    @com.mybatisflex.annotation.Column(value = "required_col",typeHandler = BoolFieldTypeHandler.class)
    private Boolean required;

    /**
     * 配置json字符串
     */
    @Schema(description = "配置json字符串")
    @com.mybatisflex.annotation.Column("props_col")
    private String props;

    /**
     * 字段
     */
    @Schema(description = "字段")
    @com.mybatisflex.annotation.Column("key_col")
    private String key;
}
