package cc.flyflow.outer.api.constants;

import lombok.Getter;

/**
 * 审批结果
 */
@Getter
public enum ApproveResultEnum implements IBaseEnum<Integer> {

    PASS( "同意",1),
    REFUSE( "拒绝",2),
    CANCEL( "撤销",3),

    ;


    ApproveResultEnum(String label, int value) {
        this.label = label;
        this.value = value;
    }

    private String label;
    private Integer value;


}
