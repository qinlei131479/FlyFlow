package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批类型枚举
 */
@Getter
@AllArgsConstructor
public enum ApproveDescTypeEnum implements IBaseEnum<String> {


    COMPLETE_CLAIM("completeClaimTaskDesc", "完成"),
    CLAIM("claimDesc", "抢单"),
    UN_CLAIM("unClaimDesc", "退单"),
    HANDLE("handleDesc", "办理"),
    SIGN_CONTRACT("signContractDesc", "签署合同"),
    VOTE("voteDesc", "投票"),
    ABSTAIN_VOTE("abstainVoteDesc", "弃权"),
    PASS("passDesc", "完成"),
    RESOLVE("resolveDesc", "完成"),
    REFUSE("refuseDesc", "拒绝"),
    BACK_JOIN("backJoinDesc", "转办"),
    BACK_JOIN_ADMIN("backJoinByAdminDesc", "管理员转交"),
    ADD_ASSIGNEE("addAssigneeDesc", "加签"),
    DEL_ASSIGNEE("delAssigneeDesc", "减签"),
    FRONT_JOIN("frontJoinDesc", "委派"),
    REJECT("rejectDesc", "驳回"),
    REVOKE("revokeDesc", "撤回"),

    COMMENT("comment", "评论"),

    ;


    private String value;

    private String label;


}
