package cc.flyflow.plugins.contract.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * 用户签署合同记录
 *
 * @author: xiaoge
 * @since 2023-07-06
 */
@Schema(description = "用户签署合同记录")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Table(value = "process_instance_sign_contract_user_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class ProcessInstanceSignContractUserRecord extends BaseEntity {


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;
    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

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
     * 任务id
     */
    @Schema(description = "任务id")
    @com.mybatisflex.annotation.Column("task_id_col")
    private String taskId;
    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    @com.mybatisflex.annotation.Column("node_unique_id_col")
    private String nodeUniqueId;
    /**
     * 签署结果  1未签署2已签署3拒签4签署中
     */
    @Schema(description = "签署结果  1未签署2已签署3拒签4签署中")
    @com.mybatisflex.annotation.Column("sign_result_col")
    private Integer signResult;
    /**
     * 签章类型
     */
    @Schema(description = "签章类型")
    @com.mybatisflex.annotation.Column("seal_type_col")
    private String sealType;
    /**
     * 签署之后的文件url
     */
    @Schema(description = "签署之后的文件url")
    @com.mybatisflex.annotation.Column("sign_url_col")
    private String signUrl;

    /**
     * 签署配置
     */
    @com.mybatisflex.annotation.Column("config_col")
    private String config;


}
