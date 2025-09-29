package cc.flyflow.biz.vo.form;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 动态表单参数对象
 */

@Schema(description = "动态表单参数对象")
@Data
public class DynamicFormListParamVo {
    /**
     * 唯一id
     */

    @Schema(description = "唯一id")
    private String randomId;

    /**
     * 流程id
     */

    @Schema(description = "流程id")
    private String flowId;
    /**
     * 参数集合
     */

    @Schema(description = "参数集合")
    private Map<String, Object> paramMap;


    /**
     * 实例id
     */

    @Schema(description = "实例id")
    private String processInstanceId;

    /**
     * 任务id
     */

    @Schema(description = "任务id")
    private String taskId;
    /**
     * 抄送id
     */

    @Schema(description = "抄送id")
    private String ccId;

    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String nodeId;
    /**
     * 表单列表
     */

    @Schema(description = "表单列表")
    private List<FormItemVO> formItemVOList;
    /**
     * 来源  现在有值就是start 表示来自发起
     */

    @Schema(description = "来源  现在有值就是start 表示来自发起")
    private String from;
    /**
     * 请求时间戳
     */
    private Long requestTime;

    /**
     * 页面变化的数据参数
     */
    private PageChangeData pageChangeData;

    @Data
    public static class PageChangeData {
        private FormItemVO form;
        private Integer layoutIndex;
        private Integer formIndex;
        private List<String> parentFormIdArray;
    }
}
