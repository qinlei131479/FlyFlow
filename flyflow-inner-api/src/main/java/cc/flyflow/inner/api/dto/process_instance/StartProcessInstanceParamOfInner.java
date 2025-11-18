package cc.flyflow.inner.api.dto.process_instance;

import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 流程实例参数对象
 * @author xiaoge
 */

@Schema(description = "流程实例参数对象")
@Data
public class StartProcessInstanceParamOfInner extends StartProcessInstanceParam {


    /**
     * 业务key
     */

    @Schema(description = "业务key")
    private String bizKey;

    /**
     * 发起人
     */

    @Schema(description = "发起人")
    private String startUserId;


    /**
     * 租户id
     */

    @Schema(description = "租户id")
    private String tenantId;

}
