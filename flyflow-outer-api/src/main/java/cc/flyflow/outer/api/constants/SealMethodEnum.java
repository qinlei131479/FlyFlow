package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 签署方式
 *
 */
public enum SealMethodEnum implements IBaseEnum<Integer> {

    KEYWORDS(1, "关键字"),
    COORDINATES (2, "坐标"),
    FREE (3, "自由拖动");

    @Getter
    private Integer value;

    @Getter
    private String label;

    SealMethodEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
