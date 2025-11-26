package cc.flyflow.outer.api.dto.processinstance;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程实例参数对象
 * @author xiaoge
 */

@Schema(description = "流程实例参数对象")
@Data
public class StartProcessInstanceParam {
    /**
     * 流程id
     */

    @Schema(description = "流程id")
    private String flowId;
    /**
     * 流程主id
     */

    @Schema(description = "流程主id")
    @NotBlank
    private String uniqueId;
    /**
     * 随机id
     */
    private String randomId;

    /**
     * 参数集合
     */

    @Schema(description = "参数集合")
    private Map<String, Object> paramMap = new HashMap<>();



    /**
     * 表单列表
     */
    private List<FormItemVO> formList;
    /**
     * 是否远程调用
     */
    private Boolean isFromRemote = false;
}
