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
public enum ApproveAssignUserExceptionBizTypeEnum implements IBaseEnum<Integer> {
    SAME_AS_STATER(1, "同发起人一致"),
    DISTINCE_APPROVE(2, "去重审批"),
    AGENT_USER(3, "代理人员"),
    ;


    private Integer value;

    private String label;
}
