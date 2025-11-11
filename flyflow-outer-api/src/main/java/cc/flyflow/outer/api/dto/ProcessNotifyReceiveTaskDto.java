package cc.flyflow.outer.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 消息通知对象
 * 异步触发器中使用的
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-09-14 17:01
 */
@Schema(description = "消息通知对象 异步触发器中使用的")
@Data
public class ProcessNotifyReceiveTaskDto {

    /**
     * 流程实例id
     */

    @Schema(description = "流程实例id")
    private String processInstanceId;

    /**
     * 节点id
     */
    private String triggerNodeId;

}
