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
 * 经办业务表
 *
 * @author xiaoge
 */

@Schema(description = "经办业务表")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "people_relation_biz", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class PeopleRelationBiz extends BaseEntity {


    /**
     * 名字
     */

    @Schema(description = "名字")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;

    /**
     * 备注
     */

    @Schema(description = "备注")
    @com.mybatisflex.annotation.Column("remark_col")
    private String remark;


    /**
     * 编码
     */

    @Schema(description = "编码")
    @com.mybatisflex.annotation.Column("code_col")
    private String code;
    /**
     * 状态 1正常2禁用
     */

    @Schema(description = "状态 1正常2禁用")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;


}
