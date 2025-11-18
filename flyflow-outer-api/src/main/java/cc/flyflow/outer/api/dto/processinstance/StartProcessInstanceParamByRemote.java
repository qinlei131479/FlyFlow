package cc.flyflow.outer.api.dto.processinstance;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 远程发起流程实例参数对象
 * @author xiaoge
 */

@Schema(description = "远程发起流程实例参数对象")
@Data
public class StartProcessInstanceParamByRemote {

    /**
     * 流程主id
     */

    @Schema(description = "流程主id")
    @NotBlank(message = "请传递流程ID")
    private String uniqueId;

    /**
     * 参数集合
     */

    @Schema(description = "参数集合")
    @NotNull(message = "请传递参数")
    @Size(message = "请传递参数",min = 1)
    private Map<String, Object> paramMap = new HashMap<>();
    /**
     * 发起人
     */

    @Schema(description = "发起人")
    @NotBlank(message = "请传递流程发起人")
    private String startUserId;

    /**
     * 租户id
     */
    @Schema(description = "租户id")
    @NotBlank(message = "请传递租户ID")
    private String tenantId;


}
