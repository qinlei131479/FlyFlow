package cc.flyflow.outer.api.dto;

import lombok.Data;

/**
 *
 * 修改人员关联参数
 *
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/28 17:13
 */
@Data
public class EditPeopleRelationDetailDto extends CreatePeopleRelationDetailDto {


    /**
     * 关联主编码
     */
    private String mainCode;

}
