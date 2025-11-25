package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 人员参与任务类型 主要是flowable用到了
 */
@Getter
public enum FlyFlowTaskIdentityLinkEnum implements IBaseEnum<String> {

    TRANSFER_TASK("转办", "transferTask"),
    DELEGATE_TASK("委派", "delegateTask"),
    COMPLETE_DELEGATE_TASK("完成委派", "completeDelegateTask"),
    ;


    private String label;
    private String value;
    FlyFlowTaskIdentityLinkEnum(String label, String value) {
        this.label = label;
        this.value = value;
    }


}
