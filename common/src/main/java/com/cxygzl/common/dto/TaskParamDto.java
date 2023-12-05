package com.cxygzl.common.dto;

import com.cxygzl.common.dto.flow.UploadValue;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 任务完成参数对象
 *
 */
@Data
public class TaskParamDto {

    /**
     * 实例id
     */
    private String processInstanceId;
    /**
     * 审批结果 同意还是拒绝
     */
    private Boolean approveResult;
    /**
     * 审批意见
     */
    private String approveDesc;
    /**
     * 多实例id集合
     */
    private List<String> processInstanceIdList;
    /**
     * 签署顺序
     */
    private Integer signOrder;
    /**
     * 审批上传的文件
     */
    private List<UploadValue> approveFileList;
    /**
     * 审批上传的图片
     */
    private List<UploadValue> approveImageList;

    /**
     * 节点id
     */
    private String nodeId;
    /**
     * 添加子流程发起人
     */
    private Boolean appendChildProcessRootId;

    /**
     * 任务id
     */
    private String taskId;
    /**
     * 用户id
     */
    private String userId;
    /**
     * 模板用户id
     */
    private String targetUserId;
    private List<String> targetUserIdList;
    private List<String> targetExecutionIdList;
    private List<String> targetUserNameList;
    private String targetUserName;
    /**
     * 参数
     */
    private Map<String,Object> paramMap;
    /**
     * 任务本地变量
     */
    private Map<String,Object> taskLocalParamMap;


    /**
     * 目标节点
     */
    private String targetNodeId;

    private List<String> nodeIdList;
    private List<String> taskIdList;
    /**
     * 执行id
     */
    private String executionId;
    /**
     * 签名url
     */
    private String signUrl;
    /**
     * 原始文件地址
     */
    private String oriFileUrl;
    /**
     * 签章图片的集合
     */
    private List<SignContractImg> signContractImgList;
    /**
     * 页面的宽度
     */
    private Float pageWidth;
    /**
     * 页面高度
     */
    private Float pageHeight;

    /**
     * 签署合同签章图片信息
     */
    @Data
    public static class SignContractImg{

        private String url;

        private Float fx;

        private Float fy;

        private Float width;

        private Float height;

        private Integer page;

    }

}
