package com.cxygzl.common.dto;

import com.cxygzl.common.dto.flow.UploadValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 任务完成参数对象
 *
 */
@ApiModel(description = "任务完成参数对象")
@Data
public class TaskParamDto {

    /**
     * 实例id
     */
    @ApiModelProperty(value = "实例id", position = 1)
    private String processInstanceId;
    /**
     * 审批结果 同意还是拒绝
     */
    @ApiModelProperty(value = "审批结果 同意还是拒绝", position = 2)
    private Boolean approveResult;
    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见", position = 3)
    private String approveDesc;
    /**
     * 多实例id集合
     */
    @ApiModelProperty(value = "多实例id集合", position = 4)
    private List<String> processInstanceIdList;
    /**
     * 签署顺序
     */
    @ApiModelProperty(value = "签署顺序", position = 5)
    private Integer signOrder;
    /**
     * 审批上传的文件
     */
    @ApiModelProperty(value = "审批上传的文件", position = 6)
    private List<UploadValue> approveFileList;
    /**
     * 审批上传的图片
     */
    @ApiModelProperty(value = "审批上传的图片", position = 7)
    private List<UploadValue> approveImageList;

    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 8)
    private String nodeId;
    /**
     * 添加子流程发起人
     */
    @ApiModelProperty(value = "添加子流程发起人", position = 9)
    private Boolean appendChildProcessRootId;

    /**
     * 任务id
     */
    @ApiModelProperty(value = "任务id", position = 10)
    private String taskId;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 11)
    private String userId;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 模板用户id
     */
    @ApiModelProperty(value = "模板用户id", position = 12)
    private String targetUserId;
    /**
     * 模板用户id集合
     */
    @ApiModelProperty(value = "模板用户id集合", position = 13)
    private List<String> targetUserIdList;
    /**
     * 目标执行id集合
     */
    @ApiModelProperty(value = "目标执行id集合", position = 14)
    private List<String> targetExecutionIdList;
    /**
     * 目标用户名字集合
     */
    @ApiModelProperty(value = "目标用户名字集合", position = 15)
    private List<String> targetUserNameList;
    /**
     * 目标用户名称
     */
    @ApiModelProperty(value = "目标用户名称", position = 16)
    private String targetUserName;
    /**
     * 参数
     */
    @ApiModelProperty(value = "参数", position = 17)
    private Map<String,Object> paramMap;
    /**
     * 任务本地变量
     */
    @ApiModelProperty(value = "任务本地变量", position = 18)
    private Map<String,Object> taskLocalParamMap;


    /**
     * 目标节点
     */
    @ApiModelProperty(value = "目标节点", position = 19)
    private String targetNodeId;
    /**
     * 节点id集合
     */
    @ApiModelProperty(value = "节点id集合", position = 20)
    private List<String> nodeIdList;
    /**
     * 任务id集合
     */
    @ApiModelProperty(value = "任务id集合", position = 21)
    private List<String> taskIdList;
    /**
     * 执行id
     */
    @ApiModelProperty(value = "执行id", position = 22)
    private String executionId;
    /**
     * 签名url
     */
    @ApiModelProperty(value = "签名url", position = 23)
    private String signUrl;
    /**
     * 原始文件地址
     */
    @ApiModelProperty(value = "原始文件地址", position = 24)
    private String oriFileUrl;
    /**
     * 签章图片的集合
     */
    @ApiModelProperty(value = "签章图片的集合", position = 25)
    private List<SignContractImg> signContractImgList;


    /**
     * 签署合同签章图片信息
     */
    @ApiModel(description = "签署合同签章图片信息")
    @Data
    public static class SignContractImg{
        /**
         * 页面的宽度
         */
        @ApiModelProperty(value = "页面的宽度", position = 26)
        private Float pageWidth;
        /**
         * 页面高度
         */
        @ApiModelProperty(value = "页面高度", position = 27)
        private Float pageHeight;

        /**
         * 签署合同的url
         */
        @ApiModelProperty(value = "签署合同的url", position = 1)
        private String url;
        /**
         * 页面x坐标
         */
        @ApiModelProperty(value = "页面x坐标", position = 2)
        private Float fx;
        /**
         * 页面y坐标
         */
        @ApiModelProperty(value = "页面y坐标", position = 3)
        private Float fy;
        /**
         * 图片宽度
         */
        @ApiModelProperty(value = "图片宽度", position = 4)
        private Float width;
        /**
         * 图片高度
         */
        @ApiModelProperty(value = "图片高度", position = 5)
        private Float height;
        /**
         * 页码
         */
        @ApiModelProperty(value = "页码", position = 6)
        private Integer page;

    }

}
