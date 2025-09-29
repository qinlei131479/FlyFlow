package cc.flyflow.outer.api.dto.form;

import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.node.EmptyNode;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 表单
 */
@Schema(description = "表单")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormItemVO {
    /**
     * 表单id
     */

    @Schema(description = "表单id")
    private String id;
    /**
     * 表单权限  R E H
     */

    @Schema(description = "表单权限  R E H")
    private String perm;
    /**
     * 是否显示表单标题
     */
    private Boolean showTitle = true;
    /**
     * 标题位置  left right top
     */
    private String labelPosition = "top";
    /**
     * 标题居左或者居右  标签的宽度
     */
    private int labelWidth = 150;
    /**
     * 禁用打印选项
     */
    private Boolean disablePrint = false;
    /**
     * 禁止标题选项
     */
    private Boolean disableTitle = false;
    /**
     * 是否显示表单提示语表单
     */
    private Boolean showPlaceholder = true;
    /**
     * 是否显示必填
     */
    private Boolean showRequiredConfig = true;
    /**
     * 标题图标
     */

    @Schema(description = "标题图标")
    private String icon;
    /**
     * 表单名称
     */

    @Schema(description = "表单名称")
    private String name;
    /**
     * 表单类型 {@link FormTypeEnum}
     */

    @Schema(description = "表单类型 {@link FormTypeEnum}")
    private String type;

    /**
     * 是否必须
     */

    @Schema(description = "是否必须")
    private Boolean required;
    /**
     * 是否可以打印
     */

    @Schema(description = "是否可以打印")
    private Boolean printable;
    /**
     * 表单类型名称
     */

    @Schema(description = "表单类型名称")
    private String typeName;
    /**
     * 显示提示语
     */

    @Schema(description = "显示提示语")
    private String placeholder;
    /**
     * 表单属性
     */

    @Schema(description = "表单属性")
    private Props props;
    /**
     * 表格表单中用过的  占用的列数
     */
    private Integer colSpan;
    /**
     * 表格表单中用过的  占用的行数
     */
    private Integer rowSpan;
    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    private List<DynamicFormConfig> dynamicFormConfig;
    /**
     * 动态表单存储 --后端代码没用到 仅仅存储前端数据使用
     */

    @Schema(description = "动态表单存储 --后端代码没用到 仅仅存储前端数据使用")
    private Object dynamicForm;
    /**
     * 表单顺序
     */

    @Schema(description = "表单顺序")
    private Integer formIndex;

    /**
     * 动态表单配置
     */

    @Schema(description = "动态表单配置")
    @Data
    public static class DynamicFormConfig {

        /**
         * 表单配置
         */

        @Schema(description = "表单配置")
        private List<FormConfig> list;
        /**
         * 节点条件
         */

        @Schema(description = "节点条件")
        @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", defaultImpl = EmptyNode.class)
        private EmptyNode condition;

        /**
         * 表单配置
         */

        @Schema(description = "表单配置")
        @Data
        public static class FormConfig {
            /**
             * 配置值
             */

            @Schema(description = "配置值")
            private Object value;

            /**
             * 表单id
             */
            @Schema(description = "表单id")
            private String formId;

            /**
             * 配置条件
             */

            @Schema(description = "配置条件")
            private String contentConfig;
            /**
             * 最小值最大值配置是固定值还是来自表单
             */

            @Schema(description = "最小值最大值配置是固定值还是来自表单")
            private Boolean from;
        }


    }

    /**
     * 表单属性
     */

    @Schema(description = "表单属性")
    @Data
    public static class Props {
        /**
         * 位置 left center right
         * 标题表单用到了
         */
        private String align;
        /**
         * 是否显示边框  现在只有tablelayout有
         */
        private Boolean showBorder;

        /**
         * 是否是私有变量值 如果true 则变量值存储在任务私有变量里
         */

        @Schema(description = "是否是私有变量值 如果true 则变量值存储在任务私有变量里")
        private Boolean privateVal;

        /**
         * 是否平铺展开  单选多选用到了
         */
        @Schema(description = "是否平铺展开  单选多选用到了")
        private Boolean expand;

        /**
         * 远程配置
         */

        @Schema(description = "远程配置")
        private HttpSetting remoteConfig;

        /**
         * 1手动 2远程
         */

        @Schema(description = "1手动 2远程")
        private Integer dataFrom;
        /**
         * 统计总数
         */

        @Schema(description = "统计总数")
        private Boolean sum;

        /**
         * 表单值
         */

        @Schema(description = "表单值")
        private Object value;
        /**
         * 模板 现在只有附件表单用到了
         */
        private Object template;

        /**
         * 状态列表
         */
        private List<String> statusList;
        /**
         * 数据是否是空的
         */

        @Schema(description = "数据是否是空的")
        private Boolean isBlank = false;
        /**
         * 表单选项
         */

        @Schema(description = "表单选项")
        private Object options;
        /**
         * 是否可以选择自己
         */

        @Schema(description = "是否可以选择自己")
        private Boolean self;
        /**
         * 多选单选
         */

        @Schema(description = "多选单选")
        private Boolean multi;
        /**
         * 是否默认值是发起人
         */

        @Schema(description = "是否默认值是发起人")
        private Boolean defaultRoot;
        /**
         * 旧的表单
         */

        @Schema(description = "旧的表单")
        private Object oriForm;
        /**
         * 列宽度比例
         * 现在用到了子表单中 是为了保证多个子表单 列宽度一致 保持形状
         */
        private List<Integer> colWidthRate = new ArrayList<>();
        /**
         * 表格表单中 计算的宽度比例 是个百分比 比如宽度是20%
         */
        private Integer colWidth;
        /**
         * 最小长度
         */

        @Schema(description = "最小长度")
        private Integer minLength;
        /**
         * 最大长度
         */

        @Schema(description = "最大长度")
        private Integer maxLength;
        /**
         * 数量
         * 分栏表单里用到了
         * 表格表单的列数
         */

        @Schema(description = "数量 分栏表单里用到了")
        private Integer num;
        /**
         * 表格表单里的 行数
         */
        private Integer rowNum;
        /**
         * 小数位数
         */

        @Schema(description = "小数位数")
        private Integer radixNum;
        /**
         * 最大尺寸/数量等
         */

        @Schema(description = "最大尺寸/数量等")
        private Integer maxSize;
        /**
         * 是否显示中文大写
         */

        @Schema(description = "是否显示中文大写")
        private Boolean showChinese;
        /**
         * 正则表达式
         */

        @Schema(description = "正则表达式")
        private String regex;
        /**
         * 正则表达式描述
         */

        @Schema(description = "正则表达式描述")
        private String regexDesc;
        /**
         * 单位
         */

        @Schema(description = "单位")
        private String unit;
        /**
         * 是否可以选半个  比如评分表单
         */

        @Schema(description = "是否可以选半个  比如评分表单")
        private Boolean halfSelect;
        /**
         * 表达式集合  公式表达中使用
         */

        @Schema(description = "表达式集合  公式表达中使用")
        private List<Object> expList;

        /**
         * 是否使用上次的内容
         * 签名表单
         */

        @Schema(description = "是否使用上次的内容 签名表单")
        private Boolean lastContent;
        /**
         * 是否只读
         */

        @Schema(description = "是否只读")
        private Boolean readonly;
        /**
         * 文件后缀集合
         */

        @Schema(description = "文件后缀集合")
        private Object suffixArray;
        /**
         * 最大值
         */

        @Schema(description = "最大值")
        private Object max;
        /**
         * 最小值
         */

        @Schema(description = "最小值")
        private Object min;

        /**
         * 高度  在网页表单中用到了
         */

        @Schema(description = "高度  在网页表单中用到了")
        private Integer height;

        /**
         * 是否加粗 在标题表单用到了
         */
        private Boolean fontBold;
        /**
         * 字体大小 表单表单用到了
         */
        private Integer fontSize;
        /**
         * 上面 的距离 表单表单用到了
         */
        private Integer marginTop;
        /**
         * 下面的距离 表单表单用到了
         */
        private Integer marginBottom;
        /**
         * 字典
         */
        private String dictType;
        /**
         * 位置  分割线用到了
         */
        private String position;
        /**
         * 》0 就表示需要重新请求了
         * 为啥用数字不用boolean呢？因为如果连续两次变化  都是true 前端watch无法触发事件
         */
        private Long reloadRemoteDataFlag = -1L;
    }

}
