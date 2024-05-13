package cc.flyflow.biz.vo;

import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cn.hutool.core.lang.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema
@Data
public class ProcessInstanceCopyVo extends ProcessInstanceCopy {

    @Schema(hidden = true)
    private String startUserName;
    /**
     * 发起人头像
     */
    @Schema(description = "发起人头像")
    private String startUserAvatarUrl;
    /**
     *  表单值显示
     */
    @Schema(description = "表单值显示")
    private List<Dict> formValueShowList;

    @Schema(hidden = true)
    private Integer processInstanceResult;
    @Schema(hidden = true)
    private Integer processInstanceStatus;

    /**
     * 流程实例业务编码
     */
    @Schema(description = "流程实例业务编码")
    private String processInstanceBizCode;
    /**
     * 正在处理的人员显示
     */

    @Schema(description = "正在处理的人员显示")
    private String taskAssignShow;
    /**
     * 发起时间显示
     */

    @Schema(description = "发起时间显示")
    private String startTimeShow;

}
