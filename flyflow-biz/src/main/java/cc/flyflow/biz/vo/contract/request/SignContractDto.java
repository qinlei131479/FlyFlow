package cc.flyflow.biz.vo.contract.request;

import lombok.Data;

/**
 * @className: SignContract
 * @author: zhj
 * @date: 2025/9/13 13:48
 * @Version: 1.0
 * @description:
 */
@Data
public class SignContractDto {
    /**
     * 任务id
      */
    private String taskId;

    /**
     * 签署的pdf文件
     */
    private String pdfUrl;

    /**
     * 节点唯一id
     */
    private String nodeUniqueId;
    /**
     * 个人签章图片
     */
    private String personalSignUrl;

}
