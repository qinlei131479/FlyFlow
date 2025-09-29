package cc.flyflow.biz.vo;

import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 流程数据参数对象
 */

@Schema(description = "流程数据参数对象")
@Data
public class ProcessDataQueryVO extends PageQueryDto {


    /**
     * 流程id
     */

    @Schema(description = "流程id")
    private String flowId;
    /**
     * 流程编码
     */

    @Schema(description = "流程编码")
    private String processBizCode;
    /**
     * 流程id集合
     */

    @Schema(description = "流程id集合")
    private List<String> flowIdList;
    /**
     * 流程主id集合
     */
    @Schema(description = "流程主id集合")
    private List<String> uniqueIdList;
    /**
     * 流程结束时间 开始-结束
     */

    @Schema(description = "流程结束时间 开始-结束")
    private List<String> finishTime;
    /**
     * 流程发起时间  开始结束
     */

    @Schema(description = "流程发起时间  开始结束")
    private List<String> startTime;
    /**
     * 发起人集合
     */

    @Schema(description = "发起人集合")
    private List<NodeUser> starterList;
    /**
     * 流程状态 {@link ProcessInstanceRecordStatusEnum}
     */

    @Schema(description = "流程状态 {@link ProcessInstanceRecordStatusEnum}")
    private Integer status;
    /**
     * 流程结果
     */
    private Integer result;
    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 状态列表
     */
    private List<Integer> statusList;


}
