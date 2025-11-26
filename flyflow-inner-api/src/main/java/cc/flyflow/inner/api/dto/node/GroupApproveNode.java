package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.config.ExpireSetting;
import cc.flyflow.inner.api.dto.node.config.Listener;
import cc.flyflow.inner.api.dto.node.config.Refuse;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;


/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
@JsonTypeName("22")
public class GroupApproveNode extends Node {
    /**
     * 通过数量即认为审批通过
     */
    private Integer approvePassNum;

    /**
     * 分组人
     */
    private List<SuperUserNode> groupUserList;

    /**
     * 过期设置
     */

    @Schema(description = "过期设置")
    private ExpireSetting expireSetting;
    /**
     * 审批拒绝时
     */

    @Schema(description = "审批拒绝时")
    private Refuse refuse;


    /**
     * 是否需要签名
     */

    @Schema(description = "是否需要签名")
    private Boolean needSignature;
    /**
     * 是否需要填写审批意见
     */
    private Boolean needApproveDesc = false;
    /**
     * 审批结果回传表单
     */
    private String backFormOfApproveResultConfig;
    /**
     * 监听器
     */

    @Schema(description = "监听器")
    private Listener listener;

    /**
     * 表单权限
     */

    @Schema(description = "表单权限")
    private Map<String, String> formPerms;

    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;
}
