package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 节点枚举
 */
@Getter
public enum NodeTypeEnum implements IBaseEnum<Integer> {

    ROOT("根节点", 0, false,"{}_user_task"),
    END("结束", -1, false),
    MERGE_GATEWAY("聚合网关", -2, false),

    APPROVAL("审批节点", 1, false,"{}"),
    GROUP_APPROVAL("分组审批", 22, false),
    CROSS_TENANT_APPROVAL("跨租户审批节点", 20, false),
    CROSS_TENANT_HANDLE("跨租户办理节点", 21, false),
    HANDLE("办理节点", 17, false),
    VOTE("投票节点", 18, false),
    SIGN_CONTRACT("签署合同", 12, false),
    ASYNC_SUB_PROCESS("异步子流程", 16, false),
    EDIT_DATA("编辑数据", 13, false),
    DEL_DATA("删除数据", 14, false),
    CLAIM("抢单", 15, false),
    CC("抄送节点", 2, false),
    EXCLUSIVE_GATEWAY("条件分支", 4, true),
    INCLUSIVE_GATEWAY("包容分支", 8, true),
    PARALLEL_GATEWAY("并行分支", 5, true),
    EMPTY("空", 3, false),
    TRIGGER("触发器", 6, false),
    DELAY("延时器", 7, false),
    SUB_PROCESS("子流程", 9, false),
    ROUTE("路由", 10, false),
    ASYN_TRIGGER("异步触发器", 11, false),
    COMMENT("评论", -3, false),
    EMPTY_EXEC("空节点", 19, false),

    ;


    private String label;
    private Integer value;
    private Boolean branch;
    private String coreNodeIdFormat;

    NodeTypeEnum(String label, Integer value, Boolean branch) {
        this.label = label;
        this.value = value;
        this.branch = branch;
    }

    NodeTypeEnum(String label, Integer value, Boolean branch, String coreNodeIdFormat) {
        this.label = label;
        this.value = value;
        this.branch = branch;
        this.coreNodeIdFormat = coreNodeIdFormat;
    }

    public static NodeTypeEnum getByValue(int value) {
        return IBaseEnum.getEnumByValue(value, NodeTypeEnum.class);
    }

    /**
     * 是不是跨租户的
     *
     * @param value
     * @return
     */
    public static boolean isCrossTenant(int value) {
        return CROSS_TENANT_APPROVAL.getValue() == value || CROSS_TENANT_HANDLE.getValue() == value;
    }


}
