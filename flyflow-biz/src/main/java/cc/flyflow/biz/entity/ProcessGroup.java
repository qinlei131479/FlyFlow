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


@Schema
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_group", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessGroup extends BaseEntity {


    /**
     * 分组名
     */

    @Schema(description = "分组名")
    @com.mybatisflex.annotation.Column("group_name_col")
    private String groupName;

    /**
     * 排序
     */

    @Schema(description = "排序")
    @com.mybatisflex.annotation.Column("sort_col")
    private Integer sort;


}
