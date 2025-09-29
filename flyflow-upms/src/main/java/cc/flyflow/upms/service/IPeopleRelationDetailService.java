package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.CreatePeopleRelationDetailDto;
import cc.flyflow.outer.api.dto.EditPeopleRelationDetailDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationDetail;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface IPeopleRelationDetailService extends IService<PeopleRelationDetail> {

    /**
     * 保存人员关系
     *
     * @param createPeopleRelationDetailDto
     * @return
     */
    R<Object> add(CreatePeopleRelationDetailDto createPeopleRelationDetailDto);

    /**
     * 修改人员关系
     *
     * @param editPeopleRelationDetailParamDto
     * @return
     */
    R<Object> edit(EditPeopleRelationDetailDto editPeopleRelationDetailParamDto);

    /**
     * 查询详细数据
     *
     * @param bizCode
     * @param mainCode
     * @return
     */
    R<CreatePeopleRelationDetailDto> queryDetail(String bizCode, String mainCode);

    /**
     * 删除人员关系
     *
     * @param bizCode
     * @param mainCodeList
     * @return
     */
    R<Object> delete(String bizCode, List<String> mainCodeList);
}
