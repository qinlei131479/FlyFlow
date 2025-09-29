package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationMain;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface IPeopleRelationMainService extends IService<PeopleRelationMain> {

    /**
     * 查询列表
     *
     * @param bizCode
     * @return
     */
    R<List<PeopleRelationMain>> queryList(String bizCode);

}
