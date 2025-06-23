package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("12")
@Data
public class SignContractNode extends SuperUserNode {
    private static final long serialVersionUID = 1L;
    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;


    /**
     * 文件列表
     */

    @Schema(description = "文件列表")
    private List<UploadValue> fileList;
    /**
     * 是否可以拒签---签署合同
     */

    @Schema(description = "是否可以拒签---签署合同")
    private Boolean refuseAble;
    /**
     * 是否是否来自上传
     */

    @Schema(description = "是否是否来自上传")
    private Boolean fileFromUpload;
    /**
     * 通知http设置
     */

    @Schema(description = "通知http设置")
    private HttpSetting notifySetting;
    /**
     * 文件来源http配置
     */

    @Schema(description = "文件来源http配置")
    private HttpSetting fileFromRemoteSetting;
    /**
     * 合同印章来源配置
     */

    @Schema(description = "合同印章来源配置")
    private HttpSetting signatureFromRemoteSetting;

    /**
     * 签署类型
     */

    @Schema(description = "签署类型")
    private Integer signType;
}
