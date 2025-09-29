package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 节点的过期设置类型枚举
 */
@Getter
public enum NodeExpireSettingTypeEnum implements IBaseEnum<Integer> {

    NOTIFY("通知提醒", 1),
    PASS("自动通过", 2),
    REFUSE("自动拒绝", 3),

    ;


    NodeExpireSettingTypeEnum(String label, int value) {
        this.label = label;
        this.value = value;
    }

    private String label;
    private Integer value;


}
