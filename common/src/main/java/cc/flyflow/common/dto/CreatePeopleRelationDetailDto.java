package cc.flyflow.common.dto;

import cc.flyflow.common.dto.flow.NodeUser;
import lombok.Data;

import java.util.List;

/**
 *
 * 创建人员关联参数
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 17:13
 */
@Data
public class CreatePeopleRelationDetailDto {

    /**
     * 经办人列表
     */
    private List<NodeUser> handleUserList;
    /**
     * 参与人列表
     */
    private List<NodeUser> joinUserList;
    /**
     * 业务编码
     */
    private String bizCode;

}
