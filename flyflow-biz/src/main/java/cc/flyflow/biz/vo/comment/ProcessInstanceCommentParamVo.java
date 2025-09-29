package cc.flyflow.biz.vo.comment;

import cc.flyflow.outer.api.dto.form.UploadValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ProcessInstanceCommentParamVo {

    /**
     * 审批上传的文件
     */

    @Schema(description = "审批上传的文件")
    private List<UploadValue> approveFileList;
    /**
     * 审批上传的图片
     */

    @Schema(description = "审批上传的图片")
    private List<UploadValue> approveImageList;

    /**
     * 实例id
     */

    @Schema(description = "实例id")
    private String processInstanceId;
    /**
     * 抄送id
     */
    private String ccId;
    /**
     * 审批意见
     */

    @Schema(description = "审批意见")
    private String approveDesc;
    /**
     * 回复的id
     */
    private String parentId;
    /**
     * 回复的人id
     */
    private String parentUserId;

}
