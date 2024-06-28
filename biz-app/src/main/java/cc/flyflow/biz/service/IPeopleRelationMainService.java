package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.PeopleRelationMain;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IPeopleRelationMainService extends IService<PeopleRelationMain> {

    /**
     * 查询列表
     * @param bizCode
     * @return
     */
    R<List<PeopleRelationMain>> queryList(String bizCode);

}
