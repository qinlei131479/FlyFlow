package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 任务类型
 */
@Getter
public enum TaskTypeEnum  implements IBaseEnum<String>{

    HANDLE( "办理","handle"),
    VOTE( "投票","vote"),
    ABSTAIN_VOTE( "弃权","abstainVote"),
    CLAIM( "抢单","claim"),
    PASS( "同意","pass"),
    RESOLVE( "同意","resolve"),
    REFUSE( "拒绝","refuse"),
    REJECT( "驳回","reject"),
    REVOKE( "撤回","revoke"),
    FRONT_JOIN( "委派","frontJoin"),
    BACK_JOIN( "转办","backJoin"),
    BACK_JOIN_ADMIN( "管理员转交","backJoinByAdmin"),
    CANCEL( "取消","cancel"),
    ADD_ASSIGNEE( "加签","addAssignee"),
    DEL_ASSIGNEE( "减签","delAssignee"),
    COMPLETE_SIGN_CONTRACT( "签署合同","CompleteSignContract"),
    ;


    TaskTypeEnum(String label, String value) {
        this.label = label;
        this.value = value;
    }

    private String label;
    private String value;


}
