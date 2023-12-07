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
    @ApiModelProperty(value = "前置通知", position = 1)
    private HttpSetting frontNotify;
    /**
     * 后置通知
     */
    @ApiModelProperty(value = "后置通知", position = 2)
    private HttpSetting backNotify;
    /**
     * 前置检查
     */
    @ApiModelProperty(value = "前置检查", position = 3)
    private HttpSetting frontCheck;
    /**
     * 启动报表对象
     */
    @ApiModelProperty(value = "启动报表对象", position = 4)
    private DbRecord dbRecord;
    /**
     * 去重
     */
    @ApiModelProperty(value = "去重", position = 5)
    private Distinct distinct;
    /**
     * 自定义流程编码对象
     */
    @ApiModelProperty(value = "自定义流程编码对象", position = 6)
    private CustomRule customRule;
    /**
     * 撤销
     */
    @ApiModelProperty(value = "撤销", position = 7)
    private Cancel cancel;

    /**
     * 自定义编码
     */
    @ApiModel(description = "自定义编码")
    @Data
    public static class CustomRule {
        /**
         * 是否启用
         */
        @ApiModelProperty(value = "是否启用", position = 1)
        private Boolean enable;
        /**
         * 前缀
         */
        @ApiModelProperty(value = "前缀", position = 2)
        private String prefix;
        /**
         * 中间类型
         */
        @ApiModelProperty(value = "中间类型", position = 3)
        private Integer middle;
        /**
         * 最后的序号
         */
        @ApiModelProperty(value = "最后的序号", position = 4)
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
        @ApiModelProperty(value = "是否启用", position = 1)
        private Boolean enable;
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
        @ApiModelProperty(value = "是否启用", position = 1)
        private Boolean enable = false;
        /**
         * 天数
         */
        @ApiModelProperty(value = "天数", position = 2)
        private Integer num;
    }

    /**
     * 是否去重
     * {@link com.cxygzl.common.constants.ProcessInstanceConstant.ProcessSettingDistinctValueClass}
     */
    @ApiModel(description = "是否去重 {@link com.cxygzl.common.constants.ProcessInstanceConstant.ProcessSettingDistinctValueClass}")
    @Data
    public static class Distinct {
        /**
         * 是否启用
         */
        @ApiModelProperty(value = "是否启用", position = 1)
        private Boolean enable;
        /**
         * 去重类型 {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}
         */
        @ApiModelProperty(value = "去重类型 {@link ProcessInstanceConstant.ProcessSettingDistinctValueClass}", position = 2)
        private Integer value;
    }

}
