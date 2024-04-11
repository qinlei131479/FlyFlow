package cc.flyflow.biz.vo;

import cc.flyflow.common.dto.flow.FormItemVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 查询对象
 */
@ApiModel(description = "查询对象")
@Data
public class QueryFormListParamVo {
    /**
     * 唯一id
     */
    @ApiModelProperty("唯一id")
    private String randomId;

    /**
     * 流程id
     */
    @ApiModelProperty("流程id")
    private String flowId;
    /**
     * 参数集合
     */
    @ApiModelProperty("参数集合")
    private Map<String,Object> paramMap;


    /**
     * 实例id
     */
    @ApiModelProperty("实例id")
    private String processInstanceId;

    /**
     * 任务id
     */
    @ApiModelProperty("任务id")
    private String taskId;
    /**
     * 抄送id
     */
    @ApiModelProperty("抄送id")
    private Long ccId;
    /**
     * 表单唯一id
     */
    @ApiModelProperty("表单唯一id")
    private String formUniqueId;
    /**
     * 节点id
     */
    @ApiModelProperty("节点id")
    private String nodeId;
    /**
     * 表单列表
     */
    @ApiModelProperty("表单列表")
    private List<FormItemVO> formItemVOList;
    /**
     * 来源  现在有值就是start 表示来自发起
     */
    @ApiModelProperty("来源  现在有值就是start 表示来自发起")
    private String from;
}
