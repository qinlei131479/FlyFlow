package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("12")
@Data
public class SignContractNode extends SuperUserNode {
    /**
     * 没有人时处理方式
     */
    @ApiModelProperty("没有人时处理方式")
    private Nobody nobody;


    /**
     * 文件列表
     */
    @ApiModelProperty("文件列表")
    private List<UploadValue> fileList;
    /**
     * 是否可以拒签---签署合同
     */
    @ApiModelProperty("是否可以拒签---签署合同")
    private Boolean refuseAble;
    /**
     * 是否是否来自上传
     */
    @ApiModelProperty("是否是否来自上传")
    private Boolean fileFromUpload;
    /**
     * 通知http设置
     */
    @ApiModelProperty("通知http设置")
    private HttpSetting notifySetting;
    /**
     * 文件来源http配置
     */
    @ApiModelProperty("文件来源http配置")
    private HttpSetting fileFromRemoteSetting;
    /**
     * 合同印章来源配置
     */
    @ApiModelProperty("合同印章来源配置")
    private HttpSetting signatureFromRemoteSetting;

    /**
     * 签署类型
     */
    @ApiModelProperty("签署类型")
    private Integer signType;
}
