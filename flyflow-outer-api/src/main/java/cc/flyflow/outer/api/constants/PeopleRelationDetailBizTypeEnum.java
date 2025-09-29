package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人员关联详细业务类型枚举
 */
@Getter
@AllArgsConstructor
public enum PeopleRelationDetailBizTypeEnum implements IBaseEnum<String>{

    JOIN("join","参与人"),
    HANDLE("handle","经办人"),



    ;





    private String value;

    private String label;


}
