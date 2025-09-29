package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 状态枚举
 *
 */
public enum YesNoEnum implements IBaseEnum<Integer> {

    YES(1, "启用"),
    NO(0, "禁用");

    @Getter
    private Integer value;

    @Getter
    private String label;

    YesNoEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }

    public static Integer convertFromBoolean(Boolean b) {
        if (b == null) {
            return null;
        }
        if (b) {
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();

    }
}
