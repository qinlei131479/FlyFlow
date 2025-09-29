package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 印章类型
 *
 */
public enum SignResultEnum implements IBaseEnum<Integer> {

    UNSTARTED(1, "未开始"),
    SUCCESS(2, "已盖章"),
    REFUSE(3, "拒绝盖章"),
    PROCESSING(4, "盖章中"),
    ;

    @Getter
    private Integer value;

    @Getter
    private String label;

    SignResultEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
