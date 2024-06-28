package cc.flyflow.common.dto.flow;

import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 22:54
 */
@Data
public class PeopleRelation {
    /**
     * 业务编码
     */
    private String bizCode;
    private String bizName;
    /**
     * 人员来源
     */
    private String peopleFrom;

}
