package cc.flyflow.common.dto;

import lombok.Data;

/**
 *
 * 修改人员关联参数
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 17:13
 */
@Data
public class EditPeopleRelationDetailDto extends CreatePeopleRelationDetailDto {


    /**
     * 关联主编码
     */
    private String mainCode;

}
