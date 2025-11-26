package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @className: ApproveAssignUserExceptionTypeEnum
 * @author: xiaoge
 * @date: 2025/7/16 20:56
 * @Version: 1.0
 * @description:
 */
@Getter
@AllArgsConstructor
public enum ApproveAssignUserExceptionTypeEnum implements IBaseEnum<Integer> {
    SAME_AS_STATER_INGORE(1, "同发起人一致，不处理"),
    SAME_AS_STATER_ADMIN(2, "同发起人一致，流程管理员处理"),
    SAME_AS_STATER_DEPT_LEADER(3, "同发起人一致，部门主管处理"),
    SAME_AS_STATER_PARENT(4, "同发起人一致，直属领导处理"),
    APPROVE_DISTINCT_IGNORE(5, "审批去重，不审批了"),
    USER_AGENT(6, "人员代理"),

    ;


    private Integer value;

    private String label;
}
