package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程设置
 */

@Schema(description = "流程设置")
@NoArgsConstructor
@Data
public class FlowSettingDto {
    /**
     * 是否只能自动发起流程
     */
    private Boolean onlyAutoInitiate = false;
    /**
     * 限制发起流程并发
     */
    private Boolean limitStartProcess = false;

    /**
     * 节点前置通知
     */

    @Schema(description = "节点前置通知")
    private HttpSetting frontNodeNotify;
    /**
     * 节点后置通知
     */

    @Schema(description = "节点后置通知")
    private HttpSetting backNodeNotify;

    /**
     * 前置通知
     */

    @Schema(description = "前置通知")
    private HttpSetting frontNotify;
    /**
     * 发起流程初始化表单
     */
    private HttpSetting startInitForm;
    /**
     * 后置通知
     */

    @Schema(description = "后置通知")
    private HttpSetting backNotify;
    /**
     * 前置检查
     */

    @Schema(description = "前置检查")
    private HttpSetting frontCheck;
    /**
     * 启动报表对象
     */

    @Schema(description = "启动报表对象")
    private Report report;
    /**
     * 去重
     */

    @Schema(description = "去重")
    private Distinct distinct;
    /**
     * 自定义流程编码对象
     */

    @Schema(description = "自定义流程编码对象")
    private CustomRule customRule;
    /**
     * 撤销
     */

    @Schema(description = "撤销")
    private Cancel cancel;
    /**
     * 打印模板
     */

    @Schema(description = "打印模板")
    private PrintTemplate printTemplate;

    /**
     * 数据标题
     */
    private DataTileConfig dataTileConfig;

    /**
     * 数据标题配置
     */
    @Data
    public static class DataTileConfig {
        /**
         * html内容
         */
        private String htmlContent;
        /**
         * 数据内容
         */
        private String dataContent;
    }

    /**
     * 自定义编码
     */
    @Schema(description = "自定义编码")
    @Data
    public static class CustomRule {
        /**
         * 是否启用
         */

        @Schema(description = "是否启用")
        private Boolean enable;
        /**
         * 前缀
         */

        @Schema(description = "前缀")
        private String prefix;
        /**
         * 中间类型
         */

        @Schema(description = "中间类型")
        private Integer middle;
        /**
         * 最后的序号
         */

        @Schema(description = "最后的序号")
        private Integer serino;
    }

    /**
     * 是否记录报表
     */

    @Schema(description = "是否记录报表")
    @Data
    public static class Report {
        /**
         * 是否启用
         */

        @Schema(description = "是否启用")
        private Boolean enable;
    }

    /**
     * 自定义打印模板
     */

    @Schema(description = "自定义打印模板")
    @Data
    public static class PrintTemplate {
        /**
         * 是否启用
         */

        @Schema(description = "是否启用")
        private Boolean enable;
        /**
         * 模板内容
         */

        @Schema(description = "模板内容")
        private String content;
    }

    /**
     * 撤销配置
     */

    @Schema(description = "撤销配置")
    @Data
    public static class Cancel {
        /**
         * 是否启用
         */

        @Schema(description = "是否启用")
        private Boolean enable = false;
        /**
         * 天数
         */

        @Schema(description = "天数")
        private Integer num;
    }

    /**
     * 是否去重
     * {@link FlyFlowConstant.ProcessSettingDistinctValueClass}
     */

    @Schema(description = "是否去重 {@link FlyFlowConstant.ProcessSettingDistinctValueClass}")
    @Data
    public static class Distinct {
        /**
         * 是否启用
         */

        @Schema(description = "是否启用")
        private Boolean enable;
        /**
         * 去重类型 {@link FlyFlowConstant.ProcessSettingDistinctValueClass}
         */

        @Schema(description = "去重类型 {@link FlyFlowConstant.ProcessSettingDistinctValueClass}")
        private Integer value;
    }

}
