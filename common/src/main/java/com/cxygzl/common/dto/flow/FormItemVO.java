package com.cxygzl.common.dto.flow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 表单
 */
@ApiModel(description = "表单")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormItemVO {
    /**
     * 表单id
     */
    @ApiModelProperty(value = "表单id", position = 1)
    private String id;
    /**
     * 表单权限  R E H
     */
    @ApiModelProperty(value = "表单权限  R E H", position = 2)
    private String perm;
    /**
     *  标题图标
     */
    @ApiModelProperty(value = "标题图标", position = 3)
    private String icon;
    /**
     * 表单名称
     */
    @ApiModelProperty(value = "表单名称", position = 4)
    private String name;
    /**
     * 表单类型 {@link com.cxygzl.common.constants.FormTypeEnum}
     */
    @ApiModelProperty(value = "表单类型 {@link com.cxygzl.common.constants.FormTypeEnum}", position = 5)
    private String type;

    /**
     * 是否必须
     */
    @ApiModelProperty(value = "是否必须", position = 6)
    private Boolean required;
    /**
     * 是否可以打印
     */
    @ApiModelProperty(value = "是否可以打印", position = 7)
    private Boolean printable;
    /**
     * 表单类型名称
     */
    @ApiModelProperty(value = "表单类型名称", position = 8)
    private String typeName;
    /**
     * 显示提示语
     */
    @ApiModelProperty(value = "显示提示语", position = 9)
    private String placeholder;
    /**
     * 表单属性
     */
    @ApiModelProperty(value = "表单属性", position = 10)
    private Props props;
    /**
     * 动态表单配置
     */
    @ApiModelProperty(value = "动态表单配置", position = 11)
    private List<DynamicFormConfig> dynamicFormConfig;
    /**
     * 动态表单存储 --后端代码没用到 仅仅存储前端数据使用
     */
    @ApiModelProperty(value = "动态表单存储 --后端代码没用到 仅仅存储前端数据使用", position = 12)
    private Object dynamicForm;


    /**
     * 动态表单配置
     */
    @ApiModel(description = "动态表单配置")
    @Data
    public static class DynamicFormConfig{

        /**
         * 表单配置
         */
        @ApiModelProperty(value = "表单配置", position = 1)
        private List<FormConfig> list;
        /**
         * 节点条件
         */
        @ApiModelProperty(value = "节点条件", position = 2)
        private Node condition;

        /**
         * 表单配置
         */
        @ApiModel(description = "表单配置")
        @Data
        public static class FormConfig {
            /**
             * 配置值
             */
            @ApiModelProperty(value = "配置值", position = 1)
            private Object value;
            /**
             * 配置条件
             */
            @ApiModelProperty(value = "配置条件", position = 2)
            private String contentConfig;
        }


    }

    /**
     * 表单属性
     */
    @ApiModel(description = "表单属性")
    @Data
    public static class Props{
        /**
         * 远程配置
         */
        private HttpSetting remoteConfig;
        /**
         * 1手动 2远程
         */
        private Integer dataFrom;

        /**
         * 表单值
         */
        @ApiModelProperty(value = "表单值", position = 1)
        private Object value;
        /**
         * 表单选项
         */
        @ApiModelProperty(value = "表单选项", position = 2)
        private Object options;
        /**
         * 是否可以选择自己
         */
        @ApiModelProperty(value = "是否可以选择自己", position = 3)
        private Boolean self;
        /**
         * 多选单选
         */
        @ApiModelProperty(value = "多选单选", position = 4)
        private Boolean multi;
        /**
         * 是否默认值是发起人
         */
        @ApiModelProperty(value = "是否默认值是发起人", position = 5)
        private Boolean defaultRoot;
        /**
         * 旧的表单
         */
        @ApiModelProperty(value = "旧的表单", position = 6)
        private Object oriForm;
        /**
         * 最小长度
         */
        @ApiModelProperty(value = "最小长度", position = 7)
        private Integer minLength;
        /**
         * 最大长度
         */
        @ApiModelProperty(value = "最大长度", position = 8)
        private Integer maxLength;
        /**
         * 小数位数
         */
        @ApiModelProperty(value = "小数位数", position = 9)
        private Integer radixNum;
        /**
         * 最大尺寸/数量等
         */
        @ApiModelProperty(value = "最大尺寸/数量等", position = 10)
        private Integer maxSize;
        /**
         * 是否显示中文大写
         */
        @ApiModelProperty(value = "是否显示中文大写", position = 11)
        private Boolean showChinese;
        /**
         * 正则表达式
         */
        @ApiModelProperty(value = "正则表达式", position = 12)
        private String regex;
        /**
         * 正则表达式描述
         */
        @ApiModelProperty(value = "正则表达式描述", position = 13)
        private String regexDesc;
        /**
         * 单位
         */
        @ApiModelProperty(value = "单位", position = 14)
        private String unit;
        /**
         * 是否可以选半个  比如评分表单
         */
        @ApiModelProperty(value = "是否可以选半个  比如评分表单", position = 15)
        private Boolean halfSelect;
        /**
         * 表达式集合  公式表达中使用
         */
        @ApiModelProperty(value = "表达式集合  公式表达中使用", position = 16)
        private List expList;

        /**
         * 是否使用上次的内容
         * 签名表单
         */
        @ApiModelProperty(value = "是否使用上次的内容 签名表单", position = 17)
        private Boolean lastContent;
        /**
         * 是否只读
         */
        @ApiModelProperty(value = "是否只读", position = 18)
        private Boolean readonly;
        /**
         * 文件后缀集合
         */
        @ApiModelProperty(value = "文件后缀集合", position = 19)
        private Object suffixArray;
        /**
         * 最大值
         */
        @ApiModelProperty(value = "最大值", position = 20)
        private Object max;
        /**
         * 最小值
         */
        @ApiModelProperty(value = "最小值", position = 21)
        private Object min;
    }

}
