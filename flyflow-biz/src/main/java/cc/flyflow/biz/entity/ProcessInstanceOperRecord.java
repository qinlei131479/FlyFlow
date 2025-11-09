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
 * <p>
 * 流程操作记录
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程操作记录 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_oper_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceOperRecord extends BaseEntity {


    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;


    /**
     * 标题
     */
    @com.mybatisflex.annotation.Column("title_col")
    private String title;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;
    /**
     * 流程租户id
     */
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;

    /**
     * 节点id
     */
    @Schema(description = "节点id")
    @com.mybatisflex.annotation.Column("node_id_col")
    private String nodeId;
    /**
     * 主id  即flyflow的节点id
     */
    @com.mybatisflex.annotation.Column("main_node_id_col")
    private String mainNodeId;
    /**
     * 节点名称
     */
    @Schema(description = "节点名称")
    @com.mybatisflex.annotation.Column("node_name_col")
    private String nodeName;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;

    /**
     * 评论内容
     */
    @Schema(description = "评论内容")
    @com.mybatisflex.annotation.Column("comment_col")
    private String comment;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型")
    @com.mybatisflex.annotation.Column("oper_type_col")
    private String operType;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述")
    @com.mybatisflex.annotation.Column("oper_desc_col")
    private String operDesc;

    /**
     * 图片列表
     */
    @Schema(description = "图片列表")
    @com.mybatisflex.annotation.Column("image_list_col")
    private String imageList;
    /**
     * 合同
     */
    @com.mybatisflex.annotation.Column("contract_url_col")
    private String contractUrl;

    /**
     * 文件列表
     */
    @Schema(description = "文件列表")
    @com.mybatisflex.annotation.Column("file_list_col")
    private String fileList;
    /**
     * 签名的url
     */
    @Schema(description = "签名的url")
    @com.mybatisflex.annotation.Column("sign_url_col")
    private String signUrl;

    /**
     * 任务id
     */
    @Schema(description = "任务id")
    @com.mybatisflex.annotation.Column("task_id_col")
    private String taskId;

}
