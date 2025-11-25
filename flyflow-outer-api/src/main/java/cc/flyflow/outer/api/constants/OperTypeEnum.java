package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 操作类型
 * @author xiaoge
 */
@Getter
public enum OperTypeEnum implements IBaseEnum<String> {

    START("开始", "start"),

    PASS("同意", "pass"),
    HANDLE("办理", "handle"),
    COMPLETE_VOTE_TASK("投票", "completeVoteTask"),
    COMPLETE_CLAIM_TASK("完成抢单任务", "completeClaimTask"),
    CLAIM("抢单", "claim"),
    UN_CLAIM("退单", "unclaim"),
    PASS_SIGN_CONTRACT("签署合同", "passSignContract"),
    REFUSE_SIGN_CONTRACT("拒签合同", "refuseSignContract"),
    RESOLVE("同意", "resolve"),
    REFUSE("拒绝", "refuse"),
    ABSTAIN_VOTE("弃权", "abstainVote"),
    REJECT("驳回", "reject"),
    REVOKE("撤回", "revoke"),
    FRONT_JOIN("委派", "frontJoin"),
    BACK_JOIN("转办", "backJoin"),
    CANCEL("撤销", "cancel"),
    ADMIN_CANCEL("管理员撤销", "cancelByAdmin"),
    ADD_ASSIGNEE("加签", "addAssignee"),
    DEL_ASSIGNEE("减签", "delAssignee"),
    BACK_JOIN_ADMIN("管理员转交", "backJoinByAdmin"),

    ;


    private String label;
    private String value;
    OperTypeEnum(String label, String value) {
        this.label = label;
        this.value = value;
    }


}
