package cc.flyflow.biz.constants;

import cc.flyflow.outer.api.constants.IBaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProcessInstanceRecordStatusEnum implements IBaseEnum<Integer> {

    JXZ(1, "进行中"),
    YJS(2, "已结束"),
    YCX(3, "已撤销"),
    ;

    private Integer value;

    private String label;


}
