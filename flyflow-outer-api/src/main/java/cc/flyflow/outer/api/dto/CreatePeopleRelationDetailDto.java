package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.Data;

import java.util.List;

/**
 *
 * 创建人员关联参数
 *
 * @author xiaoge
 * @version 1.0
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
