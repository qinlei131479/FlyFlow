package cc.flyflow.upms.entity;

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
 * 经办业务关联表
 *
 * @author xiaoge
 */

@Schema(description = "经办业务关联表")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "people_relation_main", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class PeopleRelationMain extends BaseEntity {


    /**
     * 经办标题
     */

    @Schema(description = "经办标题")
    @com.mybatisflex.annotation.Column("handle_title_col")
    private String handleTitle;

    /**
     * 参与标题
     */

    @Schema(description = "参与标题")
    @com.mybatisflex.annotation.Column("join_title_col")
    private String joinTitle;


    /**
     * 编码
     */

    @Schema(description = "编码")
    @com.mybatisflex.annotation.Column("code_col")
    private String code;
    /**
     * 业务编码
     */
    @Schema(description = "业务编码")
    @com.mybatisflex.annotation.Column("biz_code_col")
    private String bizCode;


}
