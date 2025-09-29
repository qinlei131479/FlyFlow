package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 表单：选择--选项来源
 *
 */
public enum SelectFormOptionsDataFromEnum implements IBaseEnum<Integer> {

    MANUAL(1, "手动"),
    REMOTE (2, "远程"),
    DICT (3, "字典");

    @Getter
    private Integer value;

    @Getter
    private String label;

    SelectFormOptionsDataFromEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
