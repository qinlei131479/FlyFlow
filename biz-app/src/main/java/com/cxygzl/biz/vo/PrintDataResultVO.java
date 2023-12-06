package com.cxygzl.biz.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 打印数据
 * @author Huijun Zhao
 * @description
 * @date 2023-10-12 09:47
 */
@ApiModel(description = "打印数据")
@Data
public class PrintDataResultVO {
    /**
     * 流程结果
     */
    @ApiModelProperty(value = "流程结果", position = 1)
    private Integer processInstanceResult;
    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态", position = 2)
    private Integer processStatus;
    /**
     * 流程实例id
     */
    @ApiModelProperty(value = "流程实例id", position = 3)
    private String processInstanceId;
    /**
     * 流程业务key
     */
    @ApiModelProperty(value = "流程业务key", position = 4)
    private String processInstanceBizKey;
    /**
     * 流程业务编码
     */
    @ApiModelProperty(value = "流程业务编码", position = 5)
    private String processInstanceBizCode;
    /**
     * 流程状态显示
     */
    @ApiModelProperty(value = "流程状态显示", position = 6)
    private String processStatusShow;
    /**
     * 发起人姓名
     */
    @ApiModelProperty(value = "发起人姓名", position = 7)
    private String starterName;
    /**
     * 发起人部门名称
     */
    @ApiModelProperty(value = "发起人部门名称", position = 8)
    private String starterDeptName;
    /**
     * 流程名称
     */
    @ApiModelProperty(value = "流程名称", position = 9)
    private String processName;
    /**
     * 发起时间
     */
    @ApiModelProperty(value = "发起时间", position = 10)
    private String startTime;
    /**
     * 表单集合
     */
    @ApiModelProperty(value = "表单集合", position = 11)
    private List<Form> formList;
    /**
     * 审批集合
     */
    @ApiModelProperty(value = "审批集合", position = 12)
    private List<Approve> approveList;

    /**
     * 表单
     */
    @ApiModel(description = "表单")
    @Data
    public static class Form{
        /**
         * 表单名称
         */
        @ApiModelProperty(value = "表单名称", position = 1)
        private String formName;
        /**
         * 表单类型
         */
        @ApiModelProperty(value = "表单类型", position = 2)
        private String formType;
        /**
         * 表单值
         */
        @ApiModelProperty(value = "表单值", position = 3)
        private Object formValue;
        /**
         * 表单值显示
         */
        @ApiModelProperty(value = "表单值显示", position = 4)
        private String formValueShow;
    }

    /**
     * 审批对象
     */
    @ApiModel(description = "审批对象")
    @Data
    public static class Approve{
        /**
         * 节点名称
         */
        @ApiModelProperty(value = "节点名称", position = 1)
        private String nodeName;
        /**
         * 操作类型
         */
        @ApiModelProperty(value = "操作类型", position = 2)
        private String operType;
        /**
         * 评论
         */
        @ApiModelProperty(value = "评论", position = 3)
        private String desc;
    }

}
