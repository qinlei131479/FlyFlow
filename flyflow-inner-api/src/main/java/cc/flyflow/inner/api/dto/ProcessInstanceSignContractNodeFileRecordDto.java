package cc.flyflow.inner.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @className: ProcessInstanceSignContractNodeFileRecordDto
 * @author: xiaoge
 * @date: 2025/9/24 15:11
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ProcessInstanceSignContractNodeFileRecordDto {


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
    /**
     * 创建时间
     */
    private Date createTime;
}
