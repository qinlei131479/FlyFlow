package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.FormMappingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.SubProcessTimeOutConfig;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("9")
@Data
public class SubProcessNode extends Node {
    private static final long serialVersionUID = 1L;
    /**
     * 过期中断设置
     */

    @Schema(description = "过期中断设置")
    private SubProcessTimeOutConfig timeoutSetting;

    /**
     * 超时了目标节点
     */
    @Schema(description = "超时了目标节点")
    private String timeoutTargetNodeId;
    /**
     * 超时了 目标节点名称
     */
    @Schema(description = "超时了 目标节点名称")
    private String timeoutTargetNodeName;

    /**
     * 子流程发起人值
     */

    @Schema(description = "子流程发起人值")
    private String starterValue;
    /**
     * 是否自动跳过子流程发起人节点
     */
    @Schema(description = "是否自动跳过子流程发起人节点")
    private Boolean autoSkipRootNode = false;

    /**
     * 父子流程传递映射
     */

    @Schema(description = "父子流程传递映射")
    private List<FormMappingData> pcFormList;
    /**
     * 子父流程传递映射
     */

    @Schema(description = "子父流程传递映射")
    private List<FormMappingData> cpFormList;

    /**
     * 多实例下 子父表单传递的主流程的表单id
     */
    @Schema(description = "多实例下 子父表单传递的主流程的表单id")
    private String multiCpFormMainFormId;
    /**
     * 子流程名称
     */

    @Schema(description = "子流程名称")
    private String subFlowName;
    /**
     * 子流程中发起人来源{@link FlyFlowConstant.SubProcessStarterMode}
     */

    @Schema(description = "子流程中发起人来源{@link FlyFlowConstant.SubProcessStarterMode}")
    private Integer starterMode;
    /**
     * 子流程发起人为空时，设置默认发起人
     * <p>
     * 默认为主流程发起人
     */
    @Schema(description = "子流程发起人为空时，设置默认发起人 <p> 默认为主流程发起人")
    private Integer starterModeEmptyMode = FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_STARTER;


    @Schema(hidden = true)
    private List<String> subFlowIdArray;
    /**
     * 多实例表单下传递子流程的表单
     */

    @Schema(description = "多实例表单下传递子流程的表单")
    private String multipleSubFormId;

    /**
     * 会签完成比例
     */

    @Schema(description = "会签完成比例")
    private BigDecimal completeRate;
    /**
     * 子流程id
     */

    @Schema(description = "子流程id")
    private String subFlowId;
    /**
     * 多实例类型值--子流程中使用
     */

    @Schema(description = "多实例类型值--子流程中使用")
    private Object multipleModeValue;
    /**
     * 是否是多选
     */

    @Schema(description = "是否是多选")
    private Boolean multiple;
    /**
     * 多人审批方式
     */

    @Schema(description = "多人审批方式")
    private Integer multipleMode;
    /**
     * 是否串行
     */

    @Schema(description = "是否串行")
    private Boolean sequential;
    @Serial
    private void writeObject(java.io.ObjectOutputStream stream)
            throws IOException {
        stream.defaultWriteObject();
    }

    @Serial
    private void readObject(java.io.ObjectInputStream stream)
            throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }
}
