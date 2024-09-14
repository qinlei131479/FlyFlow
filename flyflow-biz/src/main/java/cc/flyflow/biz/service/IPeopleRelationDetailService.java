package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.PeopleRelationDetail;
import cc.flyflow.common.dto.CreatePeopleRelationDetailDto;
import cc.flyflow.common.dto.EditPeopleRelationDetailDto;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IPeopleRelationDetailService extends IService<PeopleRelationDetail> {

    /**
     * 保存人员关系
     * @param createPeopleRelationDetailDto
     * @return
     */
    R add(CreatePeopleRelationDetailDto createPeopleRelationDetailDto);

    /**
     * 修改人员关系
     * @param editPeopleRelationDetailParamDto
     * @return
     */
    R edit(EditPeopleRelationDetailDto editPeopleRelationDetailParamDto);

    /**
     * 查询详细数据
     * @param bizCode
     * @param mainCode
     * @return
     */
    R<CreatePeopleRelationDetailDto> queryDetail(String bizCode, String mainCode);

    /**
     * 删除人员关系
     * @param bizCode
     * @param mainCodeList
     * @return
     */
    R delete(String bizCode, List<String> mainCodeList);
}
