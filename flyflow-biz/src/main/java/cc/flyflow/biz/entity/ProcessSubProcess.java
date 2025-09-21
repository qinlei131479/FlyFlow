package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import cc.flyflow.inner.api.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 流程关联下的子流程
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-11
 */
@Schema(description = "<p> 流程关联下的子流程 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_sub_process",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class ProcessSubProcess extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 子流程id
     */
    @Schema(description = "子流程id")
    @com.mybatisflex.annotation.Column("sub_flow_id_col")
    private String subFlowId;


}
