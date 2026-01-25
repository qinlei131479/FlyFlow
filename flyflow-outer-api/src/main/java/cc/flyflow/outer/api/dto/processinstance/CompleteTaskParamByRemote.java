package cc.flyflow.outer.api.dto.processinstance;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 远程完成任务参数对象
 * @author xiaoge
 */

@Schema(description = "远程完成任务参数对象")
@Data
public class CompleteTaskParamByRemote {

    /**
     * 任务id
     */

    @Schema(description = "任务id")
    @NotBlank(message = "请传递任务id")
    private String taskId;

    /**
     * 参数集合
     */

    @Schema(description = "参数集合")
    @NotNull(message = "请传递参数")
    @Size(message = "请传递参数",min = 1)
    private Map<String, Object> paramMap = new HashMap<>();
    /**
     * 任务评论
     */
    private String approveDesc;


}
