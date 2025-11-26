package cc.flyflow.inner.api.dto.request.contract;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 节点开始了  初始化第一次存储文件记录
 *
 * @className: SaveNodeFileRecordAfterNostStartedEvent
 * @author: xiaoge
 * @date: 2025/9/24 10:44
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SaveNodeFileRecordAfterNodeStartedEvent {


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    private String flowId;


    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    private String processInstanceId;
    /**
     * 节点id
     */
    @Schema(description = "节点id")
    private String nodeId;

    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    private String nodeUniqueId;
    /**
     * 签署的文件url
     */
    @Schema(description = "签署的文件url")
    private String fileUrl;
    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    private String fileName;
}
