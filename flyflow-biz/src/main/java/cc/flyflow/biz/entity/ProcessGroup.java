package cc.flyflow.biz.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;



@Schema
@Getter
@Setter
@Accessors(chain = true)
public class ProcessGroup  extends BaseEntity {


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
