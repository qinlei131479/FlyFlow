package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.FormMappingData;
import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("9")
@Data
public class SubProcessNode extends Node {
    /**
     * 子流程发起人值
     */
    @ApiModelProperty("子流程发起人值")
    private String starterValue;
    /**
     * 父子流程传递映射
     */
    @ApiModelProperty("父子流程传递映射")
    private List<FormMappingData> pcFormList;
    /**
     * 子父流程传递映射
     */
    @ApiModelProperty("子父流程传递映射")
    private List<FormMappingData> cpFormList;

    /**
     * 多实例下 子父表单传递的主流程的表单id
     */
    private String multiCpFormMainFormId;
    /**
     * 子流程名称
     */
    @ApiModelProperty("子流程名称")
    private String subFlowName;
    /**
     * 子流程中发起人来源{@link ProcessInstanceConstant.SubProcessStarterMode}
     */
    @ApiModelProperty("子流程中发起人来源{@link ProcessInstanceConstant.SubProcessStarterMode}")
    private Integer starterMode;



    @ApiModelProperty(hidden = true)
    private List<String> subFlowIdArray;
    /**
     * 多实例表单下传递子流程的表单
     */
    @ApiModelProperty("多实例表单下传递子流程的表单")
    private String multipleSubFormId;

    /**
     * 会签完成比例
     */
    @ApiModelProperty("会签完成比例")
    private BigDecimal completeRate;
    /**
     * 子流程id
     */
    @ApiModelProperty("子流程id")
    private String subFlowId;
    /**
     * 多实例类型值--子流程中使用
     */
    @ApiModelProperty("多实例类型值--子流程中使用")
    private Object multipleModeValue;
    /**
     * 是否是多选
     */
    @ApiModelProperty("是否是多选")
    private Boolean multiple;
    /**
     * 多人审批方式
     */
    @ApiModelProperty("多人审批方式")
    private Integer multipleMode;
    /**
     * 是否串行
     */
    @ApiModelProperty("是否串行")
    private Boolean sequential;

}
