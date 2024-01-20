package com.cxygzl.common.dto;

import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.flow.HttpSetting;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程设置
 */
@ApiModel(description = "流程设置")
@NoArgsConstructor
@Data
public class FlowSettingDto {

    /**
     * 前置通知
     */
    @ApiModelProperty("前置通知")
    private HttpSetting frontNotify;
    /**
     * 后置通知
     */
    @ApiModelProperty("后置通知")
    private HttpSetting backNotify;
    /**
     * 前置检查
     */
    @ApiModelProperty("前置检查")
    private HttpSetting frontCheck;
    /**
     * 启动报表对象
     */
    @ApiModelProperty("启动报表对象")
    private DbRecord dbRecord;
    /**
     * 去重
     */
    @ApiModelProperty("去重")
    private Distinct distinct;
    /**
     * 自定义流程编码对象
     */
    @ApiModelProperty("自定义流程编码对象")
    private CustomRule customRule;
    /**
     * 撤销
     */
    @ApiModelProperty("撤销")
    private Cancel cancel;
    /**
     * 打印模板
     */
    @ApiModelProperty("打印模板")
    private PrintTemplate printTemplate;

    /**
     * 自定义编码
     */
    @ApiModel(description = "自定义编码")
    @Data
    public static class CustomRule {
        /**
         * 是否启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enable;
        /**
         * 前缀
         */
        @ApiModelProperty("前缀")
        private String prefix;
        /**
         * 中间类型
         */
        @ApiModelProperty("中间类型")
        private Integer middle;
        /**
         * 最后的序号
         */
        @ApiModelProperty("最后的序号")
        private Integer serino;
    }

    /**
     * 是否记录报表
     */
    @ApiModel(description = "是否记录报表")
    @Data
    public static class DbRecord {
        /**
         * 是否启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enable;
    }

    /**
     * 自定义打印模板
     */
    @ApiModel(description = "自定义打印模板")
    @Data
    public static class PrintTemplate {
        /**
         * 是否启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enable;
        /**
         * 模板内容
         */
        @ApiModelProperty("模板内容")
        private String content;
    }

    /**
     * 撤销配置
     */
    @ApiModel(description = "撤销配置")
    @Data
    public static class Cancel {
        /**
         * 是否启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enable = false;
        /**
         * 天数
         */
        @ApiModelProperty("天数")
        private Integer num;
    }

    /**
     * 是否去重
     * {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}
     */
    @ApiModel(description = "是否去重 {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}")
    @Data
    public static class Distinct {
        /**
         * 是否启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enable;
        /**
         * 去重类型 {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}
         */
        @ApiModelProperty("去重类型 {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}")
        private Integer value;
    }

}
