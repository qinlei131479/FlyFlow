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
 * 流程评论记录
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程评论记录 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_comment", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceComment extends BaseEntity {


    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;
    /**
     * 回复的用户id
     */
    @com.mybatisflex.annotation.Column("parent_user_id_col")
    private String parentUserId;
    /**
     * 回复的用户的租户id
     */
    @com.mybatisflex.annotation.Column("parent_user_tenant_id_col")
    private String parentUserTenantId;
    /**
     * 回复的上级id
     */
    @com.mybatisflex.annotation.Column("parent_id_col")
    private String parentId;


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
     * 评论内容
     */
    @Schema(description = "评论内容")
    @com.mybatisflex.annotation.Column("content_col")
    private String content;


    /**
     * 图片列表
     */
    @Schema(description = "图片列表")
    @com.mybatisflex.annotation.Column("image_list_col")
    private String imageList;

    /**
     * 文件列表
     */
    @Schema(description = "文件列表")
    @com.mybatisflex.annotation.Column("file_list_col")
    private String fileList;

    /**
     * 所属流程租户id
     */
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;


}
