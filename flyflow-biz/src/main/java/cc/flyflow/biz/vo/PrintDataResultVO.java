package cc.flyflow.biz.vo;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 打印数据
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-12 09:47
 */

@Schema(description = "打印数据")
@Data
public class PrintDataResultVO {
    /**
     * 自定义模板
     */

    @Schema(description = "自定义模板")
    private Boolean printTemplateEnable;
    /**
     * 自定义模板内容
     */

    @Schema(description = "自定义模板内容")
    private String printTemplateContent;

    /**
     * 流程结果
     */

    @Schema(description = "流程结果")
    private Integer processInstanceResult;
    /**
     * 流程状态
     */

    @Schema(description = "流程状态")
    private Integer processStatus;
    /**
     * 流程实例id
     */

    @Schema(description = "流程实例id")
    private String processInstanceId;
    /**
     * 流程业务key
     */

    @Schema(description = "流程业务key")
    private String processInstanceBizKey;
    /**
     * 流程业务编码
     */

    @Schema(description = "流程业务编码")
    private String processInstanceBizCode;
    /**
     * 流程状态显示
     */

    @Schema(description = "流程状态显示")
    private String processStatusShow;
    /**
     * 发起人姓名
     */

    @Schema(description = "发起人姓名")
    private String starterName;
    /**
     * 发起人部门名称
     */

    @Schema(description = "发起人部门名称")
    private String starterDeptName;
    /**
     * 流程名称
     */

    @Schema(description = "流程名称")
    private String processName;
    /**
     * 发起时间
     */

    @Schema(description = "发起时间")
    private String startTime;
    /**
     * 表单集合
     */

    @Schema(description = "表单集合")
    private List<Form> formList;
    private List<FormItemVO> formItemVOList;
    /**
     * 审批集合
     */

    @Schema(description = "审批集合")
    private List<Approve> approveList;

    /**
     * 表单
     */

    @Schema(description = "表单")
    @Data
    public static class Form {
        /**
         * 表单名称
         */

        @Schema(description = "表单名称")
        private String formName;
        /**
         * 表单类型
         */

        @Schema(description = "表单类型")
        private String formType;
        /**
         * 表单值
         */

        @Schema(description = "表单值")
        private Object formValue;
        /**
         * 表单值显示
         */

        @Schema(description = "表单值显示")
        private String formValueShow;

        private FormItemVO formItemVO;


    }

    /**
     * 审批对象
     */

    @Schema(description = "审批对象")
    @Data
    public static class Approve {
        /**
         * 节点名称
         */

        @Schema(description = "节点名称")
        private String nodeName;
        /**
         * 操作类型
         */

        @Schema(description = "操作类型")
        private String operType;
        /**
         * 评论
         */

        @Schema(description = "评论")
        private String desc;
        /**
         * 评论内容
         */
        private String comment;
        /**
         * 签名图片url
         */
        @Schema(description = "签名图片url")
        private String signUrl;
        /**
         * 节点id
         */
        private String nodeId;
    }

}
