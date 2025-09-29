package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作日表类型枚举
 */
@Getter
@AllArgsConstructor
public enum WorkDateTypeEnum implements IBaseEnum<Integer>{

    WORK(1,"工作日"),
    REST(2,"休息日"),



    ;





    private Integer value;

    private String label;


}
