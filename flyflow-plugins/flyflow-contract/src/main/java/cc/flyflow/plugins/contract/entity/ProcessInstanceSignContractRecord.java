package cc.flyflow.plugins.contract.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 *
 * 合同记录
 *
 * @author: xiaoge
 * @since 2023-07-06
 */
@Schema(description = "签署合同节点下的文件记录")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Table(value = "process_instance_sign_contract_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class ProcessInstanceSignContractRecord extends BaseEntity {


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;


    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;
    /**
     * 节点id
     */
    @Schema(description = "节点id")
    @com.mybatisflex.annotation.Column("node_id_col")
    private String nodeId;

    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    @com.mybatisflex.annotation.Column("node_unique_id_col")
    private String nodeUniqueId;
    /**
     * 签署的文件url
     */
    @Schema(description = "签署的文件url")
    @com.mybatisflex.annotation.Column("file_url_col")
    private String fileUrl;
    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    @com.mybatisflex.annotation.Column("file_name_col")
    private String fileName;
    /**
     * 签署开始时间
     */
    @com.mybatisflex.annotation.Column("sign_start_time_col")
    private Date signStartTime;
    /**
     * 签署结束时间
     */
    @com.mybatisflex.annotation.Column("sign_end_time_col")
    private Date signEndTime;
}
