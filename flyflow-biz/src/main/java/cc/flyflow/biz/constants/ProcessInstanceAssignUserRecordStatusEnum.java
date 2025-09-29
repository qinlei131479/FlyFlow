package cc.flyflow.biz.constants;

import cc.flyflow.outer.api.constants.IBaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务执行人状态
 */
@Getter
@AllArgsConstructor
public enum ProcessInstanceAssignUserRecordStatusEnum implements IBaseEnum<Integer> {


    JXZ(1, "进行中"),
    YJS(2, "已结束"),
    WCL(3, "未处理"),
    ;

    private Integer value;

    private String label;


}
